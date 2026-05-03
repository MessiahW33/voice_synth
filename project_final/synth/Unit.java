package synth;


 

public abstract class Unit 
    {
    
    public static final double hzToValue(double hz) 
        {
        if (hz > Config.SAMPLING_RATE / 2.0)
            {
            return 1.0;
            }
        if (hz < 0) 
            {
            return 0.0;
            }
        return hz * Config.INV_NYQUIST_LIMIT;
        }

    
    public static final double valueToHz(double val)
        {
        if (val <= 0)
            {
            return 0;
            }
        if (val > Config.NYQUIST_LIMIT)
            {
            return Config.NYQUIST_LIMIT;
            }
        return val * Config.NYQUIST_LIMIT;
        }

    double value = 0.0;

    
    public double getValue() { return value; }

    
    public void setValue(double value) { this.value = value; }

    
    protected abstract double tick(long tickCount);

    
    public void doUpdate(long tickCount) 
        {
        setValue(tick(tickCount));
        }
    }
