


import synth.*;

      
        
public class ADSR extends Unit 
    {
    static final int START = 0;
    static final int ATTACK = 1;
    static final int DECAY = 2;
    static final int SUSTAIN = 3;
    static final int RELEASE = 4;
    int state = START;

    Unit attackLevel = new Constant(1.0);
    Unit attackTime = new Constant(0.01);
    Unit decayTime = new Constant(0.5);
    Unit sustainLevel = new Constant(1.0);
    Unit releaseTime = new Constant(0.01);
    Unit gate = new Constant(0);
    
    
    double startTime = 0;
    double endTime = 0;
    double startLevel = 0;
    double endLevel = 0;

    static final double TIME_MULTIPLIER = Config.SAMPLING_RATE;

    
    public void setAttackTime(Unit attackTime) { this.attackTime = attackTime; }
    public void setAttackLevel(Unit attackLevel) { this.attackLevel = attackLevel; }
    public void setDecayTime(Unit decayTime) { this.decayTime = decayTime; }
    public void setSustainLevel(Unit sustainLevel) { this.sustainLevel = sustainLevel; }
    public void setReleaseTime(Unit releaseTime) { this.releaseTime = releaseTime; }
    public void setGate(Unit gate) { this.gate = gate; }

    double getAttackTime() { return attackTime.getValue() * TIME_MULTIPLIER; }
    double getAttackLevel() { return attackLevel.getValue(); }
    double getDecayTime() { return decayTime.getValue() * TIME_MULTIPLIER; }
    double getSustainLevel() { return sustainLevel.getValue(); }
    double getReleaseTime() { return releaseTime.getValue() * TIME_MULTIPLIER; }
    double getGate() { return gate.getValue(); }

    public double tick(long tickCount) 
        {
        switch(state)
            {
            case START:
                if (getGate() > 0.5) 
                    {
                    state = ATTACK;
                    startTime = tickCount;
                    endTime = tickCount + getAttackTime();
                    startLevel = 0.0;
                    endLevel = getAttackLevel();
                    } 
                else 
                    {
                    return 0.0;
                    }
                break;
            case ATTACK:
                if (getGate() <= 0.5) 
                    {
                    state = RELEASE;
                    double currentLevel = (startTime >= endTime) ? endLevel : startLevel + (endLevel - startLevel) * (tickCount - startTime) / (endTime - startTime);
                    startTime = tickCount;
                    endTime = tickCount + getReleaseTime();
                    startLevel = currentLevel;
                    endLevel = 0.0;
                    } 
                else if (tickCount >= endTime) 
                    {
                    state = DECAY;
                    startTime = tickCount;
                    endTime = tickCount + getDecayTime();
                    startLevel = getAttackLevel();
                    endLevel = getSustainLevel();
                    }
                break;
            case DECAY:
                if (getGate() <= 0.5) 
                    {
                    state = RELEASE;
                    double currentLevel = (startTime >= endTime) ? endLevel : startLevel + (endLevel - startLevel) * (tickCount - startTime) / (endTime - startTime);
                    startTime = tickCount;
                    endTime = tickCount + getReleaseTime();
                    startLevel = currentLevel;
                    endLevel = 0.0;
                    } 
                else if (tickCount >= endTime) 
                    {
                    state = SUSTAIN;
                    return getSustainLevel();
                    }
                break;
            case SUSTAIN:
                if (getGate() <= 0.5) 
                    {
                    state = RELEASE;
                    startTime = tickCount;
                    endTime = tickCount + getReleaseTime();
                    startLevel = getSustainLevel();
                    endLevel = 0.0;
                    } 
                else 
                    {
                    return getSustainLevel();
                    }
                break;
            case RELEASE:
                if (getGate() > 0.5) 
                    {
                    state = ATTACK;
                    double currentLevel = (startTime >= endTime) ? endLevel : startLevel + (endLevel - startLevel) * (tickCount - startTime) / (endTime - startTime);
                    startTime = tickCount;
                    endTime = tickCount + getAttackTime();
                    startLevel = currentLevel;
                    endLevel = getAttackLevel();
                    } 
                else if (tickCount >= endTime) 
                    {
                    state = START;
                    return 0.0;
                    }
                break;
            default:                
                System.err.println("ADSR Internal Error: this should be unreachable");
                return 0.0;
            }
        
        if (startTime >= endTime) 
            {
            return endLevel;
            }
        return startLevel + (endLevel - startLevel) * (tickCount - startTime) / (endTime - startTime);
        }
    }
