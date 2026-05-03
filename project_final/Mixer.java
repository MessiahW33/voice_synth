import synth.*;

public class Mixer extends Unit
    {
    Unit[] inputs;
    Unit[] amplitudeMods;
    
    public Mixer(int numInputs)
        {
        inputs = new Unit[numInputs];
        amplitudeMods = new Unit[numInputs];
        for (int i = 0; i < numInputs; i++)
            {
            inputs[i] = new Constant(0);
            amplitudeMods[i] = new Constant(0);
            }
        }
        
    public Mixer(Unit[] inputs, Unit[] amplitudeMods)
        {
        this.inputs = inputs;
        this.amplitudeMods = amplitudeMods;
        }
        
    public Unit getInput(int val) { return inputs[val]; }
    public void setInput(int val, Unit input) { inputs[val] = input; }

    public Unit getAmplitudeMod(int val) { return amplitudeMods[val]; }
    public void setAmplitudeMod(int val, Unit unit) { amplitudeMods[val] = unit; }

    public double tick(long tickCount)
        {
        double sum = 0.0;
        for (int i = 0; i < inputs.length; i++)
            {
            double val = (inputs[i].getValue() - 0.5) * amplitudeMods[i].getValue();
            sum += val;
            }
            
        return sum + 0.5;
        }
    }
