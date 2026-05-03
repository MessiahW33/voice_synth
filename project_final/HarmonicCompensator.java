import synth.*;

public class HarmonicCompensator extends Unit
    {
    private static final int MAX_HARMONICS = 64;
    private static final int SPECTRUM_SAMPLES = 1024;
    private static final long UPDATE_INTERVAL = 64;

    private Unit frequencyUnit = new Constant(hzToValue(220.0));
    private Unit brightnessUnit = new Constant(0.35);
    private Unit[] formantFrequencyUnits = new Unit[0];
    private Unit[] formantBandwidthUnits = new Unit[0];
    private Unit[] formantGainUnits = new Unit[0];

    private double referenceHz = 220.0;
    private double minGain = 0.45;
    private double maxGain = 2.6;
    private double smoothing = 0.08;

    private final double[] sourceSpectrum = new double[MAX_HARMONICS];
    private double lastBrightness = Double.NaN;
    private double smoothedGain = 1.0;
    private double cachedDesiredGain = 1.0;

    public void setFrequencyUnit(Unit frequencyUnit)
        {
        this.frequencyUnit = frequencyUnit;
        }

    public void setBrightnessUnit(Unit brightnessUnit)
        {
        this.brightnessUnit = brightnessUnit;
        }

    public void setFormantFrequencyUnits(Unit[] formantFrequencyUnits)
        {
        this.formantFrequencyUnits = formantFrequencyUnits;
        }

    public void setFormantBandwidthUnits(Unit[] formantBandwidthUnits)
        {
        this.formantBandwidthUnits = formantBandwidthUnits;
        }

    public void setFormantGainUnits(Unit[] formantGainUnits)
        {
        this.formantGainUnits = formantGainUnits;
        }

    public void setReferenceHz(double referenceHz)
        {
        this.referenceHz = referenceHz;
        }

    public void setMinGain(double minGain)
        {
        this.minGain = minGain;
        }

    public void setMaxGain(double maxGain)
        {
        this.maxGain = maxGain;
        }

    public void setSmoothing(double smoothing)
        {
        this.smoothing = smoothing;
        }

    public double tick(long tickCount)
        {
        double f0 = valueToHz(frequencyUnit.getValue());
        if (f0 <= 0.0)
            {
            smoothedGain += (1.0 - smoothedGain) * smoothing;
            return smoothedGain;
            }

        double brightness = clamp01(brightnessUnit.getValue());
        if (Double.isNaN(lastBrightness) || Math.abs(brightness - lastBrightness) > 0.0005)
            {
            lastBrightness = brightness;
            rebuildSourceSpectrum(brightness);
            cachedDesiredGain = estimateCompensation(f0);
            }
        else if (tickCount % UPDATE_INTERVAL == 0)
            {
            cachedDesiredGain = estimateCompensation(f0);
            }

        smoothedGain += (cachedDesiredGain - smoothedGain) * smoothing;
        return smoothedGain;
        }

    private double estimateCompensation(double f0)
        {
        double currentEnergy = estimateOutputEnergy(f0);
        double referenceEnergy = estimateOutputEnergy(referenceHz);
        double gain = Math.sqrt(referenceEnergy / Math.max(currentEnergy, 1.0e-12));
        if (gain < minGain) gain = minGain;
        if (gain > maxGain) gain = maxGain;
        return gain;
        }

    private double estimateOutputEnergy(double f0)
        {
        if (f0 <= 0.0 || formantFrequencyUnits.length == 0)
            {
            return 1.0;
            }

        int harmonicCount = (int)Math.floor(Config.NYQUIST_LIMIT / f0);
        if (harmonicCount > MAX_HARMONICS) harmonicCount = MAX_HARMONICS;
        if (harmonicCount < 1) harmonicCount = 1;

        double energy = 0.0;
        for (int harmonic = 1; harmonic <= harmonicCount; harmonic++)
            {
            double harmonicHz = harmonic * f0;
            double sourceAmp = sourceSpectrum[harmonic - 1];
            double responseRe = 0.0;
            double responseIm = 0.0;

            for (int i = 0; i < formantFrequencyUnits.length; i++)
                {
                double gain = formantGainUnits[i].getValue();
                if (gain == 0.0)
                    {
                    continue;
                    }

                double formantHz = valueToHz(formantFrequencyUnits[i].getValue());
                double bandwidthHz = valueToHz(formantBandwidthUnits[i].getValue());
                double[] response = resonatorResponse(formantHz, bandwidthHz, harmonicHz);
                responseRe += gain * response[0];
                responseIm += gain * response[1];
                }

            energy += sourceAmp * sourceAmp * (responseRe * responseRe + responseIm * responseIm);
            }

        return energy + 1.0e-9;
        }

    private double[] resonatorResponse(double centerHz, double bandwidthHz, double sampleHz)
        {
        double T = Config.INV_SAMPLING_RATE;
        double R = Math.exp(-Math.PI * bandwidthHz * T);
        double C = -(R * R);
        double B = 2.0 * R * Math.cos(2.0 * Math.PI * centerHz * T);

        double a0 = -B;
        double a1 = -C;
        double b0 = 1.0 - B - C;

        double omega = 2.0 * Math.PI * sampleHz * T;
        double cos1 = Math.cos(omega);
        double sin1 = Math.sin(omega);
        double cos2 = Math.cos(2.0 * omega);
        double sin2 = Math.sin(2.0 * omega);

        double denRe = 1.0 + a0 * cos1 + a1 * cos2;
        double denIm = -a0 * sin1 - a1 * sin2;
        double denMagSq = denRe * denRe + denIm * denIm;
        if (denMagSq < 1.0e-12)
            {
            denMagSq = 1.0e-12;
            }

        return new double[] { b0 * denRe / denMagSq, -b0 * denIm / denMagSq };
        }

    private void rebuildSourceSpectrum(double brightness)
        {
        for (int harmonic = 1; harmonic <= MAX_HARMONICS; harmonic++)
            {
            double re = 0.0;
            double im = 0.0;
            for (int sample = 0; sample < SPECTRUM_SAMPLES; sample++)
                {
                double phase = (sample + 0.5) / SPECTRUM_SAMPLES;
                double value = voicedSample(phase, brightness);
                double angle = 2.0 * Math.PI * harmonic * phase;
                re += value * Math.cos(angle);
                im -= value * Math.sin(angle);
                }

            sourceSpectrum[harmonic - 1] = 2.0 * Math.sqrt(re * re + im * im) / SPECTRUM_SAMPLES;
            }
        }

    private double voicedSample(double phase, double brightness)
        {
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

        double tilt = 1.0 - 0.55 * brightness;
        double voiced = (pulse * tilt) + (Math.sin(2.0 * Math.PI * phase) * (1.0 - tilt) * 0.35);
        voiced -= 0.30 * tilt;
        return Math.tanh(voiced * 0.85) * 0.45;
        }

    private double clamp01(double value)
        {
        if (value < 0.0) return 0.0;
        if (value > 1.0) return 1.0;
        return value;
        }
    }
