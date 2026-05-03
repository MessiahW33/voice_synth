package synth;





import javax.sound.midi.*;
import java.util.*;




public class Midi implements ProvidesMidi
    {
    

    public static final String NO_DEVICE = "No Device";
    
    private static ArrayList<MidiDeviceWrapper> allDevices;
    
    private static ArrayList<MidiDeviceWrapper> inDevices;
    
    private static ArrayList<MidiDeviceWrapper> outDevices;
    private static HashMap manufacturers = null;

    static 
        {
        updateDevices();
        }

    private Object lock = new Object[0];
    
    private ArrayList<MidiMessage> nextMessages = new ArrayList<MidiMessage>();
    private MidiMessage[] empty = new MidiMessage[0];
    private InReceiver inReceiver = null;
    private Parser parser = new Parser();

    
    static void updateDevices() 
        {
        MidiDevice.Info[] midiDevices;
        try 
            {
            Class c = Class.forName("uk.co.xfactorylibrarians.coremidi4j.CoreMidiDeviceProvider");
            java.lang.reflect.Method m = c.getMethod("getMidiDeviceInfo", new Class[0]);
            midiDevices = (MidiDevice.Info[])(m.invoke(new Object[0]));
            } 
        catch (Exception ex) 
            {
            midiDevices = MidiSystem.getMidiDeviceInfo();
            }

        ArrayList allDevices = new ArrayList();
        for (int i = 0; i < midiDevices.length; i++) 
            {
            try 
                {
                MidiDevice d = MidiSystem.getMidiDevice(midiDevices[i]);
                
                if (d instanceof javax.sound.midi.Sequencer ||
                    d instanceof javax.sound.midi.Synthesizer)
                    continue;
                if (d.getMaxTransmitters() != 0 || d.getMaxReceivers() != 0) 
                    {
                    allDevices.add(new MidiDeviceWrapper(d));
                    }
                } 
            catch (Exception e) 
                {
                }
            }

        
        if (Midi.allDevices != null && Midi.allDevices.size() == allDevices.size()) 
            {
            Set set = new HashSet();
            for (int i = 0; i < Midi.allDevices.size(); i++) 
                {
                set.add(((MidiDeviceWrapper) (Midi.allDevices.get(i))).device);
                }

            boolean same = true;
            for (int i = 0; i < allDevices.size(); i++) 
                {
                if (!set.contains(((MidiDeviceWrapper) (allDevices.get(i))).device)) 
                    {
                    same = false;  
                    break;
                    }
                }

            if (same) 
                {
                return;  
                }
            }

        
        Midi.allDevices = allDevices;

        inDevices = new ArrayList();
        for (int i = 0; i < allDevices.size(); i++) 
            {
            try 
                {
                MidiDeviceWrapper mdn = (MidiDeviceWrapper) (allDevices.get(i));
                if (mdn.device.getMaxTransmitters() != 0) 
                    {
                    inDevices.add(mdn);
                    }
                } 
            catch (Exception e) 
                {
                }
            }

        outDevices = new ArrayList();
        for (int i = 0; i < allDevices.size(); i++) 
            {
            try 
                {
                MidiDeviceWrapper mdn = (MidiDeviceWrapper) (allDevices.get(i));
                if (mdn.device.getMaxReceivers() != 0) 
                    {
                    outDevices.add(mdn);
                    }
                } catch (Exception e) 
                {
                }
            }
        }

    
    public static String format(MidiMessage message) 
        {
        if (message instanceof MetaMessage) 
            {
            return "A MIDI File MetaMessage (shouldn't happen)";
            } 
        else if (message instanceof SysexMessage) 
            {
            return "Sysex";
            } 
        else 
            {
            ShortMessage s = (ShortMessage) message;
            int c = s.getChannel();
            String type = "Unknown";
            switch (s.getStatus()) 
                {
                case ShortMessage.ACTIVE_SENSING:
                    type = "Active Sensing";
                    c = -1;
                    break;
                case ShortMessage.CHANNEL_PRESSURE:
                    type = "Channel Pressure";
                    break;
                case ShortMessage.CONTINUE:
                    type = "Continue";
                    c = -1;
                    break;
                case ShortMessage.CONTROL_CHANGE:
                    type = "Control Change";
                    break;
                case ShortMessage.END_OF_EXCLUSIVE:
                    type = "End of Sysex Marker";
                    c = -1;
                    break;
                case ShortMessage.MIDI_TIME_CODE:
                    type = "Midi Time Code";
                    c = -1;
                    break;
                case ShortMessage.NOTE_OFF:
                    type = "Note Off";
                    break;
                case ShortMessage.NOTE_ON:
                    type = "Note On";
                    break;
                case ShortMessage.PITCH_BEND:
                    type = "Pitch Bend";
                    break;
                case ShortMessage.POLY_PRESSURE:
                    type = "Poly Pressure";
                    break;
                case ShortMessage.PROGRAM_CHANGE:
                    type = "Program Change";
                    break;
                case ShortMessage.SONG_POSITION_POINTER:
                    type = "Song Position Pointer";
                    c = -1;
                    break;
                case ShortMessage.SONG_SELECT:
                    type = "Song Select";
                    c = -1;
                    break;
                case ShortMessage.START:
                    type = "Start";
                    c = -1;
                    break;
                case ShortMessage.STOP:
                    type = "Stop";
                    c = -1;
                    break;
                case ShortMessage.SYSTEM_RESET:
                    type = "System Reset";
                    c = -1;
                    break;
                case ShortMessage.TIMING_CLOCK:
                    type = "Timing Clock";
                    c = -1;
                    break;
                case ShortMessage.TUNE_REQUEST:
                    type = "Tune Request";
                    c = -1;
                    break;
                default:    
                    {
                    System.err.println("WARNING(Midi.java): unknown message status " + s.getStatus());
                    }
                }
            return type + (c == -1 ? "" : (" (Channel " + c + ")"));
            }
        }


    
    public ArrayList<MidiDeviceWrapper> getInDevices() 
        {
        updateDevices();
        return inDevices;
        }

    
    public ArrayList<MidiDeviceWrapper> getOutDevices() 
        {
        updateDevices();
        return outDevices;
        }

    
    ArrayList<MidiDeviceWrapper> getAllDevices() 
        {
        updateDevices();
        return allDevices;
        }

    public void displayDevices() 
        {
        System.err.println("MIDI DEVICES:");
        ArrayList<MidiDeviceWrapper> in = getInDevices();
        for (int i = 0; i < in.size(); i++)
            System.err.println("" + i + ":\t" + in.get(i));
        }


    

    
    public MidiMessage[] waitForMessages() 
        {
        synchronized (lock) 
            {
            try 
                {
                lock.wait();
                return getNextMessages();
                } 
            catch (InterruptedException ex) 
                {
                return empty;
                }
            }
        }

    
    public MidiMessage[] getNextMessages() 
        {
        MidiMessage[] ret = empty;
        synchronized (lock) 
            {
            if (nextMessages.size() == 0) return empty;  
            ret = (MidiMessage[]) nextMessages.toArray(new MidiMessage[nextMessages.size()]);
            nextMessages.clear();
            }
        return ret;
        }

    
    public void setInDevice(MidiDeviceWrapper wrapper) 
        {
        synchronized (lock) 
            {
            if (inReceiver != null) 
                {
                inReceiver.close();
                }
            inReceiver = new InReceiver();
            wrapper.setReceiver(inReceiver);
            }
        }

    
    public Parser getParser() 
        {
        return parser;
        }

    

    public static class MidiDeviceWrapper 
        {
        MidiDevice device;

        MidiDeviceWrapper(MidiDevice device) 
            {
            this.device = device;
            }

        public String toLongString() 
            {
            if (device == null)
                return "No Device";
            return "Desc: " + device.getDeviceInfo().getDescription() +
                "\nName: " + device.getDeviceInfo().getName() +
                "\nVend: " + device.getDeviceInfo().getVendor() +
                "\nVers: " + device.getDeviceInfo().getVersion() +
                "\nStri: " + device.getDeviceInfo().toString();
            }

        
        public String toString() 
            {
            if (device == null)
                return "No Device";

            String desc = device.getDeviceInfo().getDescription().trim();
            String name = device.getDeviceInfo().getName();
            if (name == null)
                name = "";
            if (desc == null || desc.equals(""))
                desc = "MIDI Device";

            
            if (name.startsWith("CoreMIDI4J - "))
                name = name.substring(13).trim();
            else
                name = name.trim();

            if (name.equals(""))
                return desc.trim();
            else
                return name;
            }

        
        void setReceiver(Receiver receiver) 
            {
            if (device == null)
                return;
            try {
                if (!device.isOpen()) 
                    {
                    device.open();
                    }
                device.getTransmitter().setReceiver(receiver);
                } 
            catch (MidiUnavailableException e) 
                {
                e.printStackTrace();
                }
            }

        public Receiver getOut() 
            {
            if (device == null)
                return null;
            try 
                {
                if (!device.isOpen()) 
                    {
                    device.open();
                    }
                return device.getReceiver();
                } 
            catch (MidiUnavailableException e) 
                {
                e.printStackTrace();
                return null;
                }
            }
        }

    
    public static class CCData 
        {
        
        public static final int TYPE_RAW_CC = 0;

        
        public static final int TYPE_NRPN = 1;

        
        public static final int TYPE_RPN = 2;

        
        public int type;

        
        public int number;

        
        public int value;

        
        public int channel;

        
        public boolean validMSB = false;

        
        public boolean validLSB = false;

        
        public boolean msbSentLast = false;

        
        public boolean increment;

        public CCData(int type, int number, int value, int channel, boolean increment) 
            {
            this.type = type;
            this.number = number;
            this.value = value;
            this.increment = increment;
            this.channel = channel;
            }
        }

    public static class Parser 
        {
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        

        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        

        
        public static final int INVALID = 0;
        public static final int NRPN_START = 1;
        public static final int NRPN_END = 2;
        public static final int RPN_START = 2;
        public static final int RPN_END = 3;

        int[] status = new int[16];  

        
        
        int[] controllerNumberMSB = new int[16];

        
        
        int[] controllerNumberLSB = new int[16];

        
        int[] controllerValueMSB = new int[16];

        
        int[] controllerValueLSB = new int[16];


        
        CCData parseCC(int channel, int number, int value, boolean requireLSB, boolean requireMSB) 
            {
            

            
            if (number == 99) 
                {
                status[channel] = NRPN_START;
                controllerNumberMSB[channel] = value;
                return null;
                }

            
            else if (number == 98) 
                {
                controllerValueMSB[channel] = 0;
                if (status[channel] == NRPN_START) 
                    {
                    status[channel] = NRPN_END;
                    controllerNumberLSB[channel] = value;
                    controllerValueLSB[channel] = -1;
                    controllerValueMSB[channel] = -1;
                    } else status[channel] = INVALID;
                return null;
                }

            
            else if (number == 101) 
                {
                if (value == 127)  
                    {
                    status[channel] = INVALID;
                    }
                else 
                    {
                    status[channel] = RPN_START;
                    controllerNumberMSB[channel] = value;
                    }
                return null;
                }

            
            else if (number == 100) 
                {
                controllerValueMSB[channel] = 0;
                if (value == 127)  
                    {
                    status[channel] = INVALID;
                    } 
                else if (status[channel] == RPN_START) 
                    {
                    status[channel] = RPN_END;
                    controllerNumberLSB[channel] = value;
                    controllerValueLSB[channel] = -1;
                    controllerValueMSB[channel] = -1;
                    }
                return null;
                } 
            else if ((number == 6 || number == 38 || number == 96 || number == 97) && (status[channel] == NRPN_END || status[channel] == RPN_END))  
                {
                int controllerNumber = (((int) controllerNumberMSB[channel]) << 7) | controllerNumberLSB[channel];

                if (number == 6) 
                    {
                    controllerValueMSB[channel] = value;
                    if (requireLSB && controllerValueLSB[channel] == -1)
                        return null;
                    if (status[channel] == NRPN_END)
                        return handleNRPN(channel, controllerNumber, controllerValueLSB[channel] == -1 ? 0 : controllerValueLSB[channel], controllerValueMSB[channel], controllerValueLSB[channel] != -1, controllerValueMSB[channel] != -1, true);
                    else
                        return handleRPN(channel, controllerNumber, controllerValueLSB[channel] == -1 ? 0 : controllerValueLSB[channel], controllerValueMSB[channel], controllerValueLSB[channel] != -1, controllerValueMSB[channel] != -1, true);
                    }

                
                else if (number == 38) 
                    {
                    controllerValueLSB[channel] = value;
                    if (requireMSB && controllerValueMSB[channel] == -1)
                        return null;
                    if (status[channel] == NRPN_END)
                        return handleNRPN(channel, controllerNumber, controllerValueLSB[channel], controllerValueMSB[channel] == -1 ? 0 : controllerValueMSB[channel], controllerValueLSB[channel] != -1, controllerValueMSB[channel] != -1, false);
                    else
                        return handleRPN(channel, controllerNumber, controllerValueLSB[channel], controllerValueMSB[channel] == -1 ? 0 : controllerValueMSB[channel], controllerValueLSB[channel] != -1, controllerValueMSB[channel] != -1, false);
                    }

                
                else if (number == 96) 
                    {
                    if (value == 0)
                        value = 1;
                    if (status[channel] == NRPN_END)
                        return handleNRPNIncrement(channel, controllerNumber, value);
                    else
                        return handleRPNIncrement(channel, controllerNumber, value);
                    }

                
                else 
                    {
                    if (value == 0)
                        value = -1;
                    if (status[channel] == NRPN_END)
                        return handleNRPNIncrement(channel, controllerNumber, -value);
                    else
                        return handleRPNIncrement(channel, controllerNumber, -value);
                    }

                } else  
                {
                
                return handleRawCC(channel, number, value);
                }
            }

        
        public CCData processCC(ShortMessage message, boolean requireLSB, boolean requireMSB) 
            {
            int num = message.getData1();
            int val = message.getData2();
            int channel = message.getChannel();
            return parseCC(channel, num, val, requireLSB, requireMSB);
            }

        
        public CCData handleNRPN(int channel, int controllerNumber, int _controllerValueLSB, int _controllerValueMSB, boolean validLSB, boolean validMSB, boolean msbSentLast) 
            {
            if (_controllerValueLSB < 0 || _controllerValueMSB < 0)
                System.err.println("WARNING(Midi.java): LSB or MSB < 0.  NRPN: " + controllerNumber + "   LSB: " + _controllerValueLSB + "  MSB: " + _controllerValueMSB);
            CCData data = new CCData(CCData.TYPE_NRPN, controllerNumber, _controllerValueLSB | (_controllerValueMSB << 7), channel, false);
            data.validMSB = validMSB;
            data.validLSB = validLSB;
            data.msbSentLast = msbSentLast;
            return data;
            }

        
        public CCData handleNRPNIncrement(int channel, int controllerNumber, int delta) 
            {
            return new CCData(CCData.TYPE_NRPN, controllerNumber, delta, channel, true);
            }

        
        public CCData handleRPN(int channel, int controllerNumber, int _controllerValueLSB, int _controllerValueMSB, boolean validLSB, boolean validMSB, boolean msbSentLast) 
            {
            if (_controllerValueLSB < 0 || _controllerValueMSB < 0)
                System.err.println("WARNING(Midi.java): LSB or MSB < 0.  RPN: " + controllerNumber + "   LSB: " + _controllerValueLSB + "  MSB: " + _controllerValueMSB);
            CCData data = new CCData(CCData.TYPE_RPN, controllerNumber, _controllerValueLSB | (_controllerValueMSB << 7), channel, false);
            data.validMSB = validMSB;
            data.validLSB = validLSB;
            data.msbSentLast = msbSentLast;
            return data;
            }

        
        public CCData handleRPNIncrement(int channel, int controllerNumber, int delta) 
            {
            return new CCData(CCData.TYPE_RPN, controllerNumber, delta, channel, true);
            }

        
        public CCData handleRawCC(int channel, int controllerNumber, int value) 
            {
            return new CCData(CCData.TYPE_RAW_CC, controllerNumber, value, channel, false);
            }
        }

    
    class InReceiver implements Receiver 
        {
        boolean live = true;

        
        public void close() 
            {
            synchronized (lock) 
                {
                live = false;
                }
            }

        
        public void send(MidiMessage message, long timeStamp) 
            {
            int command = message.getStatus();              

            synchronized (lock) 
                {
                
                

                if (live) 
                    {
                    nextMessages.add(message);
                    lock.notify();
                    return;
                    }
                }
            }
        }
    }
