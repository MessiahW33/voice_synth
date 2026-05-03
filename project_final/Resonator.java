import synth.*;



public class Resonator extends Filter 
    {
    Unit frequencyUnit = new Constant(0.5);
        
    public void setFrequencyUnit(Unit frequencyUnit) 
        {
        this.frequencyUnit = frequencyUnit;
        }

    public Unit getFrequencyUnit() 
        {
        return this.frequencyUnit;
        }

    
    Unit bandwidthUnit = new Constant(0.01);
        
    public void setBandwidthUnit(Unit bandwidthUnit) 
        {
        this.bandwidthUnit = bandwidthUnit;
        }

    public Unit getBandwidthUnit() 
        {
        return this.bandwidthUnit;
        }

    void updateFilter(double centerFreq, double bandwidth)
        {
        double T = Config.INV_SAMPLING_RATE;
        
        
        double R = Math.exp(-Math.PI * bandwidth * T);
        double C = -(R * R);
        double B = 2.0 * R * Math.cos(2.0 * Math.PI * centerFreq * T);
        
        a[0] = -B;
        a[1] = -C;
        
        
        b0 = 1.0 - B - C;
        b[0] = 0.0;
        b[1] = 0.0;
        }
        
    public Resonator()
        {
        super(2);
        }
        
    public static final double MIN_CUTOFF = 0.001;       
    public static final double MAX_CUTOFF = 0.999;       
    double lastCutoff = Double.NaN;
    double lastBW = Double.NaN;
    
    public double tick(long tickCount) 
        {
        double cutoff = frequencyUnit.getValue();
        double bw = bandwidthUnit.getValue();
        if (cutoff > MAX_CUTOFF) cutoff = MAX_CUTOFF;
        if (cutoff < MIN_CUTOFF) cutoff = MIN_CUTOFF;
        if (bw < 0.00001) bw = 0.00001;
        if (lastCutoff != cutoff || lastBW != bw)
            {
            lastCutoff = cutoff;
            lastBW = bw;
            updateFilter(valueToHz(cutoff), valueToHz(bw));
            }
        return super.tick(tickCount);
        }
    }
