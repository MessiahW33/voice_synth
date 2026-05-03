

package synth;


 
public abstract class Osc extends Unit 
    {
    double state = 0;

    
    Unit frequencyUnit = new Constant(hzToValue(220));

    
    public void setFrequencyUnit(Unit frequencyUnit) { this.frequencyUnit = frequencyUnit; }
    
    public Unit getFrequencyUnit() { return this.frequencyUnit; }

    
    public double getState() { return state; }

    
    public void setState(double state) 
        { 
        
        if (state >= 1)
            {
            state = state - (int) state;            
            }
        else if (state < 0)
            {
            state = state - (int) state;            
            state += 1;
            }
        this.state = state;
        reset();
        }

    
    protected void reset() { }
                
    public double tick(long tickCount) 
        {
        double hz = valueToHz(getFrequencyUnit().getValue());
        state += hz * Config.INV_SAMPLING_RATE;
        if (state >= 1)
            {
            state -= 1;
            reset();
            }
        return state;
        }
    
    }
