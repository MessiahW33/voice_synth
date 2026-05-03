import synth.*;

import java.util.Random;

public class HumanPitch extends Unit
    {
    private Unit baseFrequency = new Constant(Unit.hzToValue(220.0));
    private Unit vibratoRate = new Constant(0.18);
    private Unit vibratoDepth = new Constant(0.01);
    private Unit driftDepth = new Constant(0.004);

    private double vibratoPhase = 0.0;
    private double drift = 0.0;
    private double driftTarget = 0.0;
    private final Random random = new Random();

    public void setBaseFrequency(Unit baseFrequency)
        {
        this.baseFrequency = baseFrequency;
        }

    public void setVibratoRate(Unit vibratoRate)
        {
        this.vibratoRate = vibratoRate;
        }

    public void setVibratoDepth(Unit vibratoDepth)
        {
        this.vibratoDepth = vibratoDepth;
        }

    public void setDriftDepth(Unit driftDepth)
        {
        this.driftDepth = driftDepth;
        }

    public double tick(long tickCount)
        {
        double baseHz = valueToHz(baseFrequency.getValue());
        if (baseHz <= 0.0)
            {
            return baseFrequency.getValue();
            }

        double rateHz = 4.0 + clamp01(vibratoRate.getValue()) * 3.0;
        vibratoPhase += rateHz * Config.INV_SAMPLING_RATE;
        if (vibratoPhase >= 1.0)
            {
            vibratoPhase -= 1.0;
            driftTarget = (random.nextDouble() * 2.0 - 1.0) * clamp01(driftDepth.getValue());
            }

        drift += (driftTarget - drift) * 0.0008;
        double vibrato = Math.sin(2.0 * Math.PI * vibratoPhase) * clamp01(vibratoDepth.getValue());
        double scale = 1.0 + vibrato + drift;
        if (scale < 0.25) scale = 0.25;

        return hzToValue(baseHz * scale);
        }

    private double clamp01(double value)
        {
        if (value < 0.0) return 0.0;
        if (value > 1.0) return 1.0;
        return value;
        }
    }
