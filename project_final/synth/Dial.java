

package synth;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.border.*;
import javax.swing.*;
import java.awt.event.*;
import java.util.concurrent.locks.*;





public class Dial extends JPanel
    {
    
    public static final int DIAL_WIDTH = 20;
    
    public static final float STROKE_WIDTH = 4.0f;
    
    public static final BasicStroke THIN_STROKE = new BasicStroke(STROKE_WIDTH / 2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL);
    
    public static final BasicStroke THICK_STROKE = new BasicStroke(STROKE_WIDTH, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL);
    
    public static final Color THIN_COLOR = Color.BLACK;
    
    public static final Color DYNAMIC_COLOR = Color.RED;
    
    public static final Color DEFAULT_STATIC_COLOR = Color.BLUE;
    
    public static final Font FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 10);
    
    public static final double DEFAULT_ALPHA = 0.99;
    
    public static final int SCALE = 256;

    
    Color staticColor = DEFAULT_STATIC_COLOR;
    
    boolean dynamicallyChanging = false;
    
    double startValue;
    
    int startY;
    
    
    
    boolean mouseDown;
    
    JLabel title = null;
    
    JLabel data = null;
    
    MidiUnit midiUnit = null;
    
    int ccParam;
    
    DialUnit dialUnit = new DialUnit();
    
    double alpha = DEFAULT_ALPHA;
    
    
    public Unit getUnit() { return dialUnit; }
    
    
    public Color getStaticColor() { return staticColor; }
    
    
    public void setStaticColor(Color color) { if (color == null) staticColor = DEFAULT_STATIC_COLOR; else staticColor = color; }
    
    
    public void setCC(MidiUnit midiUnit, int ccParam)
        {
        this.ccParam = ccParam;
        this.midiUnit = midiUnit;
        }
    
    
    public Dimension getPreferredSize() { return new Dimension(DIAL_WIDTH, DIAL_WIDTH); }
    
    
    public Dimension getMinimumSize() { return new Dimension(DIAL_WIDTH, DIAL_WIDTH); }
        
    
     
        
    public class DialUnit extends Unit
        {
        
        double internalValue = 0;
        ReentrantLock lock = new ReentrantLock();

        
        double setValueNoRepaint(double value) 
            {
            lock.lock();
            try
                {
                double val = super.getValue();
                super.setValue(value);
                return val;
                }
            finally
                {
                lock.unlock();
                }
            }
                        
        
        public void setValue(double value) 
            {
            double val = setValueNoRepaint(value);
            if (val != value) repaint();
            }
                
        
        double getDesiredValue()
            {
            lock.lock();
            try
                {
                return super.getValue();
                }
            finally
                {
                lock.unlock();
                }
            }

        
        public double getValue()
            {
            lock.lock();
            try
                {
                return internalValue;
                }
            finally
                {
                lock.unlock();
                }
            }

        public double tick(long tickCount) 
            {
            if (midiUnit != null)
                {
                if (midiUnit.isCCNew(ccParam))   
                    {
                    setValue(midiUnit.getCC(ccParam));
                    }
                }

            
            lock.lock();
            try
                {
                internalValue = alpha * internalValue + (1.0 - alpha) * super.getValue();
                }
            finally
                {
                lock.unlock();
                }
            return super.getValue();
            }
        };

    
    public void update(double val) 
        { 
        if (val < 0) val = 0; 
        if (val > 1) val = 1; 
        dialUnit.setValueNoRepaint(val);

        if (data != null)
            data.setText(" " + map(val));
        repaint();
        }

    
    public String map(double val)
        { 
        return String.format("%.4f", val); 
        }
                                
    
    Rectangle getDrawSquare()
        {
        Insets insets = getInsets();
        Dimension size = getSize();
        int width = size.width - insets.left - insets.right;
        int height = size.height - insets.top - insets.bottom;
                
        
        if (width > height)
            {
            
            int h = height;
            int w = h;
            int y = insets.top;
            int x = insets.left + (width - w) / 2;
            return new Rectangle(x, y, w, h);
            }
        else
            {
            
            int w = width;
            int h = w;
            int x = insets.left;
            int y = insets.top + (height - h) / 2;
            return new Rectangle(x, y, w, h);
            }
        }

                        
    
    AWTEventListener releaseListener = null;
    void mouseReleased(MouseEvent e)
        {          
        if (mouseDown)
            {
            mouseDown = false;
            dynamicallyChanging = false;
            repaint();
            if (releaseListener != null)
                Toolkit.getDefaultToolkit().removeAWTEventListener(releaseListener);
            }
        }
 
    
    public JPanel getLabelledDial(String label)
        {
        JPanel panel = new JPanel();
        JPanel subpanel = new JPanel();
        JPanel superpanel = new JPanel();
                        
        title = new JLabel(" " + label);
        title.setFont(FONT);
                
        data = new JLabel(" " + map(dialUnit.getDesiredValue()));
        data.setFont(FONT);
                        
        panel.setLayout(new BorderLayout());
        subpanel.setLayout(new BorderLayout());
        superpanel.setLayout(new BorderLayout());
                        
        panel.add(this, BorderLayout.WEST);
        subpanel.add(title, BorderLayout.NORTH);
        subpanel.add(data, BorderLayout.CENTER);
        panel.add(subpanel, BorderLayout.CENTER);
        superpanel.add(panel, BorderLayout.NORTH);
        return superpanel;
        }

    public Dial(double initialValue)
        {
        this(initialValue, DEFAULT_ALPHA);
        }
                
    public Dial(double initialValue, double alpha)
        {
        if (alpha <= 0) alpha = DEFAULT_ALPHA;
        else if (alpha > 1) alpha = DEFAULT_ALPHA;
        this.alpha = alpha;
        
        if (initialValue < 0) initialValue = 0;
        if (initialValue > 1) initialValue = 1;
        dialUnit.internalValue = initialValue;
        dialUnit.setValueNoRepaint(initialValue);
            
        addMouseListener(new MouseAdapter()
            {                        
            public void mousePressed(MouseEvent e)
                {                        
                mouseDown = true;
                startY = e.getY();
                startValue = dialUnit.getDesiredValue();
                dynamicallyChanging = true;
                repaint();

                if (releaseListener != null)
                    Toolkit.getDefaultToolkit().removeAWTEventListener(releaseListener);

                
                
                
                
                                
                Toolkit.getDefaultToolkit().addAWTEventListener( releaseListener = new AWTEventListener()
                    {
                    public void eventDispatched(AWTEvent e)
                        {
                        if (e instanceof MouseEvent && e.getID() == MouseEvent.MOUSE_RELEASED)
                            {
                            Dial.this.mouseReleased((MouseEvent)e);
                            }
                        }
                    }, AWTEvent.MOUSE_EVENT_MASK);
                }
                        
            MouseEvent lastRelease;
            public void mouseReleased(MouseEvent e)
                {
                if (e == lastRelease) 
                    return;
                    
                dynamicallyChanging = false;
                repaint();
                if (releaseListener != null)
                    Toolkit.getDefaultToolkit().removeAWTEventListener(releaseListener);
                lastRelease = e;
                }
            });
                        
        addMouseMotionListener(new MouseMotionAdapter()
            {
            public void mouseDragged(MouseEvent e)
                {
                
                
                int py = e.getY();                                
                int y = -(py - startY);
                int min = 0;
                int max = 1;
                double range = (max - min);
                double multiplicand = SCALE / range;
                double proposedValue = startValue + y / multiplicand;
                if (proposedValue < 0) proposedValue = 0;
                if (proposedValue > 1) proposedValue = 1;
                            
                
                if (dialUnit.getDesiredValue() != proposedValue)
                    {
                    update(proposedValue);
                    }
                }
            });

        repaint();
        }
        
        
    
    public void paintComponent(Graphics g)
        {
        Graphics2D graphics = (Graphics2D) g;
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

                
        Rectangle rect = getBounds();
        rect.x = 0;
        rect.y = 0;
        graphics.setPaint(new JLabel("").getBackground());
        graphics.fill(rect);
        rect = getDrawSquare();

        graphics.setPaint(THIN_COLOR);
        graphics.setStroke(THIN_STROKE);
        Arc2D.Double arc = new Arc2D.Double();
        
        double startAngle = 90 + (270 / 2);
        double interval = -270;
                
        arc.setArc(rect.getX() + STROKE_WIDTH / 2, rect.getY() + STROKE_WIDTH/2, rect.getWidth() - STROKE_WIDTH, rect.getHeight() - STROKE_WIDTH, startAngle, interval, Arc2D.OPEN);

        graphics.draw(arc);
        graphics.setStroke(THICK_STROKE);
        arc = new Arc2D.Double();
                
        double value = dialUnit.getDesiredValue();
        double min = 0;
        double max = 1;
        interval = -((value - min) / (double)(max - min) * 265) - 5;

        if (dynamicallyChanging)
            {
            graphics.setPaint(DYNAMIC_COLOR);
            if (value == min)
                {
                interval = -5;
                }
            }
        else
            {
            graphics.setPaint(getStaticColor());
            if (value == min)
                {
                interval = 0;
                }
            }

        arc.setArc(rect.getX() + STROKE_WIDTH / 2, rect.getY() + STROKE_WIDTH/2, rect.getWidth() - STROKE_WIDTH, rect.getHeight() - STROKE_WIDTH, startAngle, interval, Arc2D.OPEN);            
        graphics.draw(arc);
        }
    }
