

package synth;



public class Mul extends Unit 
    {
    private Unit input = new Constant(1.0);
    private Unit multiplier = new Constant(1.0);
    private Unit scale = new Constant(1.0);

    public Unit getScale() { return scale; }
    public void setScale(Unit scale) { this.scale = scale; }

    public Unit getMultiplier() { return multiplier; }
    public void setMultiplier(Unit multiplier) { this.multiplier = multiplier; }

    public Unit getInput() { return input; }
    public void setInput(Unit input) { this.input = input; }

    public double tick(long tickCount) 
        {
        return input.getValue() * multiplier.getValue() * scale.getValue();
        }
    }
