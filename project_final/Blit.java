import synth.*;




public class Blit extends Osc 
    {
    public double sincm(double x, double m)
        {
        double denominator = m * Math.sin(Math.PI * x / m);
        
        if (Math.abs(denominator) < Double.MIN_NORMAL)
            {
            return 1.0;
            }
            
        return Math.sin(Math.PI * x) / denominator;
        }

    
    
        
    protected double blit(long tickCount, double d) 
        {
        double phase = super.tick(tickCount);
        double freq = valueToHz(getFrequencyUnit().getValue());
        if (freq == 0) 
            { 
            return getValue(); 
            }
        else
            {
            double p = Config.SAMPLING_RATE / freq;
            double m = Math.floor(p / 2.0) * 2.0 + 1.0;
            return (m / p) * sincm((phase - d) * m, m);
            }
        }

    public double tick(long tickCount)
        {
        if (valueToHz(getFrequencyUnit().getValue()) == 0)
            {
            return getValue();
            }    
        else
            {
            return blit(tickCount, 0) * 0.5 + 0.5;
            }
        }
    }
