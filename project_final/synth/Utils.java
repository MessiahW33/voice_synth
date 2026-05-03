package synth;



public class Utils 
    {
    
    

    
    
    public static double fasterpow(final double a, final double b) 
        {
        final int tmp = (int) (Double.doubleToLongBits(a) >> 32);
        final int tmp2 = (int) (b * (tmp - 1072632447) + 1072632447);
        return Double.longBitsToDouble(((long) tmp2) << 32);
        }

    
    
    public static double fastpow(final double a, final double b) 
        {
        if (b == 0) 
            {
            return 1.0;
            } 
        else if (b == 1) 
            {
            return a;
            } 
        else if (b < 0) 
            {
            return 1.0 / fastpow(a, -b);
            } 
        else if (b <= 10 && b == (int) b) 
            {
            double res = a;
            for (int i = 1; i < b; i++) 
                {
                res = res * a;
                }
            return res;
            } 
        else 
            {
            double r = 1.0;
            double base = a;
            int exp = (int) b;

            
            while (exp != 0) 
                {
                if ((exp & 1) != 0) 
                    {
                    r *= base;
                    }
                base *= base;
                exp >>= 1;
                }

            
            final double b_faction = b - (int) b;
            final long tmp = Double.doubleToLongBits(a);
            final long tmp2 = (long) (b_faction * (tmp - 4606921280493453312L)) + 4606921280493453312L;
            return r * Double.longBitsToDouble(tmp2);
            }
        }

    
    
    public static double hybridpow(final double a, final double b) 
        {
        if (Math.abs(b) < 1.0)
            return Math.pow(a, b);
        return fastpow(a, b);
        }

    static String OS() 
        {
        return System.getProperty("os.name").toLowerCase();
        }

    
    public static boolean isWindows() 
        {
        return (OS().indexOf("win") >= 0);
        }

    
    public static boolean isMac() 
        {
        return (OS().indexOf("mac") >= 0 || System.getProperty("mrj.version") != null);
        }

    
    public static boolean isUnix() 
        {
        return (OS().indexOf("nix") >= 0 || OS().indexOf("nux") >= 0 || OS().indexOf("aix") > 0 );
        }

    public static double lerp(double v1, double v2, double ctime, double btime, double etime) 
        {
        double alpha = (ctime - btime) / (etime - btime);
        return (v2 - v1) * alpha + v1;
        }


    
    
    
    
    
    
    private static final int SIN_TABLE_LENGTH = 65536; 
    private static final double SIN_MULTIPLIER = SIN_TABLE_LENGTH / Math.PI / 2;
    private final static int SIN_TABLE_LENGTH_MINUS_1 = SIN_TABLE_LENGTH - 1;
    private final static int SIN_TABLE_LENGTH_DIV_4 = SIN_TABLE_LENGTH / 4;
    private final static double[] sinTable = new double[SIN_TABLE_LENGTH];

    
    public static final double fastSin(double f) 
        {
        return sinTable[((int) (f * SIN_MULTIPLIER)) & (SIN_TABLE_LENGTH - 1)];
        }

    
    public static final double fastCos(double f) 
        {
        return sinTable[((int) (f * SIN_MULTIPLIER + SIN_TABLE_LENGTH_DIV_4)) & (SIN_TABLE_LENGTH - 1)];
        }


    
    public static final double fastIntSin(double f) 
        {
        double v = f * SIN_MULTIPLIER;
        int conv = (int) v;
        double alpha = v - conv;
        
        int slot1 = conv & SIN_TABLE_LENGTH_MINUS_1;
        int slot0 = (slot1 - 1) & SIN_TABLE_LENGTH_MINUS_1;
        int slot2 = (slot1 + 1) & SIN_TABLE_LENGTH_MINUS_1;
        int slot3 = (slot2 + 1) & SIN_TABLE_LENGTH_MINUS_1;
        
        double f0 = sinTable[slot0];
        double f1 = sinTable[slot1];
        double f2 = sinTable[slot2];
        double f3 = sinTable[slot3];
        
        return alpha * alpha * alpha * (-0.5 * f0 + 1.5 * f1 - 1.5 * f2 + 0.5 * f3) +
            alpha * alpha * (f0 - 2.5 * f1 + 2 * f2 - 0.5 * f3) +
            alpha * (-0.5 * f0 + 0.5 * f2) +
            f1;
        }


    
    public static final double fastIntCos(double f) 
        {
        double v = f * SIN_MULTIPLIER + SIN_TABLE_LENGTH_DIV_4;
        int conv = (int) v;
        double alpha = v - conv;
        
        int slot1 = conv & SIN_TABLE_LENGTH_MINUS_1;
        int slot0 = (slot1 - 1) & SIN_TABLE_LENGTH_MINUS_1;
        int slot2 = (slot1 + 1) & SIN_TABLE_LENGTH_MINUS_1;
        int slot3 = (slot2 + 1) & SIN_TABLE_LENGTH_MINUS_1;
        
        double f0 = sinTable[slot0];
        double f1 = sinTable[slot1];
        double f2 = sinTable[slot2];
        double f3 = sinTable[slot3];
        
        return alpha * alpha * alpha * (-0.5 * f0 + 1.5 * f1 - 1.5 * f2 + 0.5 * f3) +
            alpha * alpha * (f0 - 2.5 * f1 + 2 * f2 - 0.5 * f3) +
            alpha * (-0.5 * f0 + 0.5 * f2) +
            f1;
        }


    private static final int SQRT_TABLE_LENGTH = 65536;
    private static final int SQRT_TABLE_LENGTH_MINUS_1 = SQRT_TABLE_LENGTH - 1;
    private static double[] sqrtTable = new double[SQRT_TABLE_LENGTH];

    
    public static double fastSqrt(final double a)
        {
        if (a >= 1) return Math.sqrt(a);
        return sqrtTable[(int)(a * SQRT_TABLE_LENGTH)];
        }

    static 
        {
        for (int i = 0; i < SIN_TABLE_LENGTH; ++i) 
            {
            sinTable[i] = (double)Math.sin((double) i * Math.PI * (2.0 / SIN_TABLE_LENGTH));
            }
                
        for (int i = 0; i < 65536; ++i) 
            {
            sqrtTable[i] = Math.sqrt(i / 65536.0);
            }
        }
        
    }
