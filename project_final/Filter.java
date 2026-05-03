import synth.*;



public class Filter extends Unit 
    {
    Unit input = new Constant(0.5);
    
    protected double b0;
    protected double[] b;
    protected double[] a;

    protected double x0;
    protected double[] x;
    protected double[] y;
        
    public Filter(int size)
        {
        this.a = new double[size];
        this.b = new double[size];
        this.x = new double[size];
        this.y = new double[size];
        }
        
    public Unit getInput() { return input; }
    public void setInput(Unit input) { this.input = input; }

    public double tick(long tickCount) 
        {
        double x0 = input.getValue() - 0.5;             
        
        
        
        double sum = b0 * x0;
        for (int i = 0; i < x.length; i++)
            {
            sum += b[i] * x[i];
            sum -= a[i] * y[i];
            }

        

        for (int i = x.length - 1; i > 0; i--)
            {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
            }
        if (x.length > 0)
            {
            x[0] = x0;
            y[0] = sum;
            }

        return sum + 0.5;                                               
        }
    }
