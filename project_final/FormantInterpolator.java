import synth.*;



public class FormantInterpolator extends Unit
    {
    
    Unit heightUnit = new Constant(0.0);       
    Unit frontnessUnit = new Constant(0.0);    

    public void setHeightUnit(Unit u) { heightUnit = u; }
    public Unit getHeightUnit() { return heightUnit; }
    public void setFrontnessUnit(Unit u) { frontnessUnit = u; }
    public Unit getFrontnessUnit() { return frontnessUnit; }

    
    public static final int NUM_FORMANTS = 4;
    static final double SMOOTHING = 0.08;

    
    
    Constant[] freqOutputs = new Constant[NUM_FORMANTS];
    Constant[] bwOutputs = new Constant[NUM_FORMANTS];
    double[] smoothedFreqHz = new double[NUM_FORMANTS];
    double[] smoothedBwHz = new double[NUM_FORMANTS];

    public Unit getFreqOutput(int formant) { return freqOutputs[formant]; }
    public Unit getBWOutput(int formant) { return bwOutputs[formant]; }

    
    
    static final double[][][] VOWEL_FREQ = {
        
        {   {730, 1090, 2440, 3400},    
            {710, 1240, 2500, 3400},    
            {660, 1720, 2410, 3400}     
        },
        
        {   {570, 840, 2410, 3400},     
            {500, 1500, 2500, 3400},    
            {530, 1840, 2480, 3400}     
        },
        
        {   {300, 870, 2240, 3400},     
            {310, 1520, 2500, 3400},    
            {270, 2290, 3010, 3500}     
        }
    };

    
    static final double[][][] VOWEL_BW = {
        
        {   {80, 90, 120, 130},         
            {80, 100, 120, 130},        
            {70, 100, 120, 130}         
        },
        
        {   {80, 80, 120, 130},         
            {70, 90, 110, 130},         
            {60, 100, 120, 130}         
        },
        
        {   {70, 80, 100, 130},         
            {60, 80, 100, 120},         
            {60, 90, 100, 120}          
        }
    };

    public FormantInterpolator()
        {
        for (int i = 0; i < NUM_FORMANTS; i++)
            {
            freqOutputs[i] = new Constant(hzToValue(500));
            bwOutputs[i] = new Constant(hzToValue(80));
            smoothedFreqHz[i] = 500;
            smoothedBwHz[i] = 80;
            }
        }

    
    double interpolate(double[][][] table, double height, double frontness, int formant)
        {
        
        double row = height * 2.0;
        int r0 = (int)Math.floor(row);
        if (r0 < 0) r0 = 0;
        if (r0 > 1) r0 = 1;       
        int r1 = r0 + 1;
        double rFrac = row - r0;
        if (rFrac < 0) rFrac = 0;
        if (rFrac > 1) rFrac = 1;

        
        double col = frontness * 2.0;
        int c0 = (int)Math.floor(col);
        if (c0 < 0) c0 = 0;
        if (c0 > 1) c0 = 1;       
        int c1 = c0 + 1;
        double cFrac = col - c0;
        if (cFrac < 0) cFrac = 0;
        if (cFrac > 1) cFrac = 1;

        
        double v00 = table[r0][c0][formant];
        double v01 = table[r0][c1][formant];
        double v10 = table[r1][c0][formant];
        double v11 = table[r1][c1][formant];

        double top = v00 + (v01 - v00) * cFrac;
        double bot = v10 + (v11 - v10) * cFrac;
        return top + (bot - top) * rFrac;
        }

    public double tick(long tickCount)
        {
        double height = heightUnit.getValue();
        double frontness = frontnessUnit.getValue();

        
        if (height < 0) height = 0;
        if (height > 1) height = 1;
        if (frontness < 0) frontness = 0;
        if (frontness > 1) frontness = 1;

        for (int i = 0; i < NUM_FORMANTS; i++)
            {
            double targetFreq = interpolate(VOWEL_FREQ, height, frontness, i);
            double targetBw = interpolate(VOWEL_BW, height, frontness, i);
            smoothedFreqHz[i] += (targetFreq - smoothedFreqHz[i]) * SMOOTHING;
            smoothedBwHz[i] += (targetBw - smoothedBwHz[i]) * SMOOTHING;
            freqOutputs[i].setValue(hzToValue(smoothedFreqHz[i]));
            bwOutputs[i].setValue(hzToValue(smoothedBwHz[i]));
            }

        
        return height * 0.5 + frontness * 0.5;
        }
    }
