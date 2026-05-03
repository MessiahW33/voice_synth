import synth.*;

import javax.swing.*;
import java.awt.*;


public class ProjectFinal extends Synth
    {
    public static void main(String[] args) 
        {
        Synth.run(new ProjectFinal(), args);
        }

    public void setup() 
        {
        
        MidiUnit midi = new MidiUnit(getMidi());
        Gate gate = new Gate(midi);
        units.add(midi);
        units.add(gate);

        
        JFrame frame = new JFrame("Formant Synthesizer");
        Box outerBox = Box.createHorizontalBox();
        frame.setContentPane(outerBox);

        
        Box sourceBox = Box.createVerticalBox();
        sourceBox.setBorder(BorderFactory.createTitledBorder("Source"));
        outerBox.add(sourceBox);

        
        Dial breathDial = new Dial(0.12);
        sourceBox.add(breathDial.getLabelledDial("Breath"));
        units.add(breathDial.getUnit());

        Dial brightnessDial = new Dial(0.35);
        sourceBox.add(brightnessDial.getLabelledDial("Brightness"));
        units.add(brightnessDial.getUnit());

        Dial vibratoRateDial = new Dial(0.2);
        sourceBox.add(vibratoRateDial.getLabelledDial("Vibrato Rate"));
        units.add(vibratoRateDial.getUnit());

        Dial vibratoDepthDial = new Dial(0.018);
        sourceBox.add(vibratoDepthDial.getLabelledDial("Vibrato Depth"));
        units.add(vibratoDepthDial.getUnit());

        Dial driftDial = new Dial(0.004);
        sourceBox.add(driftDial.getLabelledDial("Pitch Drift"));
        units.add(driftDial.getUnit());

        HumanPitch humanPitch = new HumanPitch();
        humanPitch.setBaseFrequency(midi);
        humanPitch.setVibratoRate(vibratoRateDial.getUnit());
        humanPitch.setVibratoDepth(vibratoDepthDial.getUnit());
        humanPitch.setDriftDepth(driftDial.getUnit());
        units.add(humanPitch);

        HumanVoiceSource sourceOsc = new HumanVoiceSource();
        sourceOsc.setFrequencyUnit(humanPitch);
        sourceOsc.setBreathUnit(breathDial.getUnit());
        sourceOsc.setBrightnessUnit(brightnessDial.getUnit());
        units.add(sourceOsc);

        
        Dial sourceGainDial = new Dial(1.0);
        sourceBox.add(sourceGainDial.getLabelledDial("Source Gain"));
        units.add(sourceGainDial.getUnit());

        // Boost the gain dial to compensate for parallel BPF energy loss.
        Mul sourceBoost = new Mul();
        sourceBoost.setInput(sourceGainDial.getUnit());
        sourceBoost.setMultiplier(new Constant(3.0));
        units.add(sourceBoost);

        
        Amplifier sourceAmp = new Amplifier();
        sourceAmp.setInput(sourceOsc);
        sourceAmp.setAmplitudeUnit(sourceBoost);
        units.add(sourceAmp);

        
        Box formantBox = Box.createVerticalBox();
        formantBox.setBorder(BorderFactory.createTitledBorder("Formant Control"));
        outerBox.add(formantBox);

        
        Dial heightDial = new Dial(0.0);
        formantBox.add(heightDial.getLabelledDial("Height (open→close)"));
        units.add(heightDial.getUnit());

        
        Dial frontnessDial = new Dial(0.0);
        formantBox.add(frontnessDial.getLabelledDial("Frontness (back→front)"));
        units.add(frontnessDial.getUnit());

        
        final String[] VOWELS = new String[]
            {
            "(manual)",
            "/ɑ/ (ah) open back",
            "/æ/ (ae) open front",
            "/ɛ/ (eh) mid front",
            "/ə/ (uh) mid central",
            "/ɔ/ (oh) mid back",
            "/i/ (ee) close front",
            "/u/ (oo) close back"
            };

        Options vowelPreset = new Options("Vowel Preset", VOWELS, 0)
            {
            public void update(int val)
                {
                switch(val)
                    {
                    case 0: break; 
                    case 1: heightDial.update(0.0); frontnessDial.update(0.0); break;  
                    case 2: heightDial.update(0.0); frontnessDial.update(1.0); break;  
                    case 3: heightDial.update(0.5); frontnessDial.update(1.0); break;  
                    case 4: heightDial.update(0.5); frontnessDial.update(0.5); break;  
                    case 5: heightDial.update(0.5); frontnessDial.update(0.0); break;  
                    case 6: heightDial.update(1.0); frontnessDial.update(1.0); break;  
                    case 7: heightDial.update(1.0); frontnessDial.update(0.0); break;  
                    }
                }
            };
        formantBox.add(vowelPreset);

        
        FormantInterpolator interp = new FormantInterpolator();
        interp.setHeightUnit(heightDial.getUnit());
        interp.setFrontnessUnit(frontnessDial.getUnit());
        units.add(interp);

        
        
        
        Resonator[] resonators = new Resonator[FormantInterpolator.NUM_FORMANTS];
        Dial[] formantGainDials = new Dial[FormantInterpolator.NUM_FORMANTS];
        double[] defaultGains = {1.1, 0.95, 0.55, 0.35};
        Unit[] formantFreqUnits = new Unit[FormantInterpolator.NUM_FORMANTS];
        Unit[] formantBwUnits = new Unit[FormantInterpolator.NUM_FORMANTS];
        
        for (int i = 0; i < FormantInterpolator.NUM_FORMANTS; i++)
            {
            resonators[i] = new Resonator();
            resonators[i].setInput(sourceAmp);
            resonators[i].setFrequencyUnit(interp.getFreqOutput(i));
            resonators[i].setBandwidthUnit(interp.getBWOutput(i));
            units.add(resonators[i]);
            formantFreqUnits[i] = interp.getFreqOutput(i);
            formantBwUnits[i] = interp.getBWOutput(i);
            
            formantGainDials[i] = new Dial(defaultGains[i]);
            formantBox.add(formantGainDials[i].getLabelledDial("F" + (i + 1) + " Gain"));
            units.add(formantGainDials[i].getUnit());
            }

        Unit[] resonatorUnits = new Unit[resonators.length];
        Unit[] gainUnits = new Unit[resonators.length];
        for (int i = 0; i < resonators.length; i++)
            {
            resonatorUnits[i] = resonators[i];
            gainUnits[i] = formantGainDials[i].getUnit();
            }

        HarmonicCompensator harmonicComp = new HarmonicCompensator();
        harmonicComp.setFrequencyUnit(midi);
        harmonicComp.setBrightnessUnit(brightnessDial.getUnit());
        harmonicComp.setFormantFrequencyUnits(formantFreqUnits);
        harmonicComp.setFormantBandwidthUnits(formantBwUnits);
        harmonicComp.setFormantGainUnits(gainUnits);
        harmonicComp.setReferenceHz(220.0);
        harmonicComp.setMinGain(0.45);
        harmonicComp.setMaxGain(2.6);
        harmonicComp.setSmoothing(0.08);
        units.add(harmonicComp);
        sourceBoost.setScale(harmonicComp);

        Mixer formantMixer = new Mixer(resonatorUnits, gainUnits);
        units.add(formantMixer);

        DCBlocker dcBlocker = new DCBlocker();
        dcBlocker.setInput(formantMixer);
        dcBlocker.setPole(0.995);
        units.add(dcBlocker);

        AutoLeveler autoLeveler = new AutoLeveler();
        autoLeveler.setInput(dcBlocker);
        autoLeveler.setTargetLevel(0.07);
        autoLeveler.setFloorLevel(0.0001);
        autoLeveler.setMinGain(0.65);
        autoLeveler.setMaxGain(1.4);
        units.add(autoLeveler);

        
        Box outBox = Box.createVerticalBox();
        outBox.setBorder(BorderFactory.createTitledBorder("Output"));
        outerBox.add(outBox);

        
        ADSR adsr = new ADSR();
        adsr.setGate(gate);
        units.add(adsr);

        Dial atkDial = new Dial(0.05);
        outBox.add(atkDial.getLabelledDial("Attack"));
        adsr.setAttackTime(atkDial.getUnit());
        units.add(atkDial.getUnit());

        Dial decDial = new Dial(0.1);
        outBox.add(decDial.getLabelledDial("Decay"));
        adsr.setDecayTime(decDial.getUnit());
        units.add(decDial.getUnit());

        Dial susDial = new Dial(0.8);
        outBox.add(susDial.getLabelledDial("Sustain"));
        adsr.setSustainLevel(susDial.getUnit());
        units.add(susDial.getUnit());

        Dial relDial = new Dial(0.1);
        outBox.add(relDial.getLabelledDial("Release"));
        adsr.setReleaseTime(relDial.getUnit());
        units.add(relDial.getUnit());

        
        Dial masterGainDial = new Dial(0.35);
        outBox.add(masterGainDial.getLabelledDial("Master Gain"));
        units.add(masterGainDial.getUnit());

        
        Mul adsrGain = new Mul();
        adsrGain.setInput(adsr);
        adsrGain.setMultiplier(masterGainDial.getUnit());
        units.add(adsrGain);

        Amplifier masterAmp = new Amplifier();
        masterAmp.setInput(autoLeveler);
        masterAmp.setAmplitudeUnit(adsrGain);
        units.add(masterAmp);

        
        Oscilloscope osc = new Oscilloscope();
        Oscilloscope.OUnit oUnit = osc.getUnit();
        osc.setDelay(1);
        units.add(oUnit);
        oUnit.setAmplitudeUnit(masterAmp);
        outBox.add(osc);

        
        frame.pack();
        frame.setVisible(true);

        setOutput(masterAmp);
        }
    }
