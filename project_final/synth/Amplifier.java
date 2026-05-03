package synth;


 
public class Amplifier extends Unit 
    {
    private Unit input = new Constant(1.0);
    private Unit amplitudeUnit = new Constant(1.0);
    private Unit scaleUnit = new Constant(1.0);
    
    public Unit getAmplitudeUnit() { return amplitudeUnit; }
    public void setAmplitudeUnit(Unit amplitudeUnit) { this.amplitudeUnit = amplitudeUnit; }

    public Unit getScaleUnit() { return scaleUnit; }
    public void setScaleUnit(Unit scaleUnit) { this.scaleUnit = scaleUnit; }

    public Unit getInput() { return input; }
    public void setInput(Unit input) { this.input = input; }

    public double tick(long tickCount) 
        {
        return (input.getValue() - 0.5) * amplitudeUnit.getValue() * scaleUnit.getValue() + 0.5;
        }
    }
