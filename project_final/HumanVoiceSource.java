import synth.*;

import java.util.Random;

public class HumanVoiceSource extends Osc
    {
    private Unit breathUnit = new Constant(0.12);
    private Unit brightnessUnit = new Constant(0.35);
    private final Random random = new Random();

    public void setBreathUnit(Unit breathUnit)
        {
        this.breathUnit = breathUnit;
        }

    public Unit getBreathUnit()
        {
        return breathUnit;
        }

    public void setBrightnessUnit(Unit brightnessUnit)
        {
        this.brightnessUnit = brightnessUnit;
        }

    public Unit getBrightnessUnit()
        {
        return brightnessUnit;
        }

    public double tick(long tickCount)
        {
        double phase = super.tick(tickCount);
        double freq = valueToHz(getFrequencyUnit().getValue());
        if (freq <= 0)
            {
            return getValue();
            }

        double openQuotient = 0.62;
        double pulse;

        if (phase < openQuotient)
            {
            double x = phase / openQuotient;
            pulse = Math.sin(Math.PI * x);
            pulse = pulse * pulse;
            }
        else
            {
            double x = (phase - openQuotient) / (1.0 - openQuotient);
            pulse = 0.22 * Math.exp(-5.5 * x);
            }

        double tilt = 1.0 - 0.55 * clamp01(brightnessUnit.getValue());
        double voiced = (pulse * tilt) + (Math.sin(2.0 * Math.PI * phase) * (1.0 - tilt) * 0.35);
        voiced -= 0.30 * tilt;

        double aspirationEnv = phase < openQuotient ? Math.sin(Math.PI * phase / openQuotient) : 0.15;
        double noise = (random.nextDouble() * 2.0 - 1.0) * clamp01(breathUnit.getValue()) * aspirationEnv * 0.22;

        double out = softLimit((voiced + noise) * 0.85);
        return 0.5 + out * 0.45;
        }

    private double clamp01(double value)
        {
        if (value < 0.0) return 0.0;
        if (value > 1.0) return 1.0;
        return value;
        }

    private double softLimit(double value)
        {
        return Math.tanh(value);
        }
    }
