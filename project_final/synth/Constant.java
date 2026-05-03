package synth;



public class Constant extends Unit 
    {
    public Constant(double value) 
        {
        setValue(value);
        }

    public double tick(long tickCount) 
        {
        return getValue();
        }
    }
