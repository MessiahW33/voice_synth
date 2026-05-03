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

        
        Blit sourceOsc = new Blit();
        sourceOsc.setFrequencyUnit(midi);
        units.add(sourceOsc);

        
        Dial sourceGainDial = new Dial(1.0);
        sourceBox.add(sourceGainDial.getLabelledDial("Source Gain"));
        units.add(sourceGainDial.getUnit());

        
        Amplifier sourceAmp = new Amplifier();
        sourceAmp.setInput(sourceOsc);
        sourceAmp.setAmplitudeUnit(sourceGainDial.getUnit());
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
        Unit lastInput = sourceAmp;
        
        for (int i = 0; i < FormantInterpolator.NUM_FORMANTS; i++)
            {
            resonators[i] = new Resonator();
            resonators[i].setInput(lastInput);
            resonators[i].setFrequencyUnit(interp.getFreqOutput(i));
            resonators[i].setBandwidthUnit(interp.getBWOutput(i));
            units.add(resonators[i]);
            lastInput = resonators[i];
            }

        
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

        
        Dial masterGainDial = new Dial(0.8);
        outBox.add(masterGainDial.getLabelledDial("Master Gain"));
        units.add(masterGainDial.getUnit());

        
        Mul adsrGain = new Mul();
        adsrGain.setInput(adsr);
        adsrGain.setMultiplier(masterGainDial.getUnit());
        units.add(adsrGain);

        Amplifier masterAmp = new Amplifier();
        masterAmp.setInput(lastInput);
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
