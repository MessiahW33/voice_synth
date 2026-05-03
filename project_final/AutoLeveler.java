import synth.*;

public class AutoLeveler extends Unit
    {
    private Unit input = new Constant(0.5);
    private double targetLevel = 0.12;
    private double floorLevel = 0.0001;
    private double minGain = 0.25;
    private double maxGain = 12.0;
    private double envelope = 0.0;
    private double gain = 1.0;

    private final double envAttack = coefficient(0.008);
    private final double envRelease = coefficient(0.120);
    private final double gainAttack = coefficient(0.010);
    private final double gainRelease = coefficient(0.160);

    public void setInput(Unit input)
        {
        this.input = input;
        }

    public Unit getInput()
        {
        return input;
        }

    public void setTargetLevel(double targetLevel)
        {
        this.targetLevel = targetLevel;
        }

    public void setFloorLevel(double floorLevel)
        {
        this.floorLevel = floorLevel;
        }

    public void setMinGain(double minGain)
        {
        this.minGain = minGain;
        }

    public void setMaxGain(double maxGain)
        {
        this.maxGain = maxGain;
        }

    public double tick(long tickCount)
        {
        double centered = input.getValue() - 0.5;
        double energy = centered * centered;
        double envCoeff = energy > envelope ? envAttack : envRelease;
        envelope += (energy - envelope) * envCoeff;

        double rms = Math.sqrt(Math.max(envelope, floorLevel));
        double desiredGain = targetLevel / rms;
        if (desiredGain < minGain) desiredGain = minGain;
        if (desiredGain > maxGain) desiredGain = maxGain;

        double gainCoeff = desiredGain < gain ? gainAttack : gainRelease;
        gain += (desiredGain - gain) * gainCoeff;

        return 0.5 + centered * gain;
        }

    private static double coefficient(double seconds)
        {
        if (seconds <= 0.0)
            {
            return 1.0;
            }
        return 1.0 - Math.exp(-1.0 / (seconds * Config.SAMPLING_RATE));
        }
    }
