

package synth;



public class Gate extends Unit 
    {
    MidiUnit midiUnit;

    public Gate(MidiUnit midiUnit) { this.midiUnit = midiUnit; }

    public double tick(long tickCount) 
        {
        return this.midiUnit.getGate();
        }
    }
