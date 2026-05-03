import synth.*;

public class DCBlocker extends Unit
    {
    private Unit input = new Constant(0.5);
    private double pole = 0.995;
    private double lastInput = 0.0;
    private double lastOutput = 0.0;

    public void setInput(Unit input)
        {
        this.input = input;
        }

    public Unit getInput()
        {
        return input;
        }

    public void setPole(double pole)
        {
        this.pole = pole;
        }

    public double tick(long tickCount)
        {
        double centered = input.getValue() - 0.5;
        double output = centered - lastInput + pole * lastOutput;
        lastInput = centered;
        lastOutput = output;
        return output + 0.5;
        }
    }
