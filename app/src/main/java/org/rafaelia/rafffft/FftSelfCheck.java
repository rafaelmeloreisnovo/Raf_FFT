package org.rafaelia.rafffft;

/** Independent deterministic FFT-Q16 fixture suite. Does not read any user content. */
public final class FftSelfCheck {
    private FftSelfCheck() {}
    public static final int PATTERNS = 4;
    public static boolean runAll() {
        int[] re={65536,0,0,0,0,0,0,0}, im=new int[8];
        FftQ16.forward8(re,im);
        for (int k=0;k<8;k++) if(re[k]!=65536 || im[k]!=0) return false;
        for (int k=0;k<8;k++) { re[k]=8192; im[k]=0; }
        FftQ16.forward8(re,im);
        for(int k=0;k<8;k++) if(re[k]!=(k==0?65536:0) || im[k]!=0) return false;
        for (int k=0;k<8;k++) { re[k]=(k%2==0?8192:-8192); im[k]=0; }
        FftQ16.forward8(re,im);
        for(int k=0;k<8;k++) if(re[k]!=(k==4?65536:0) || im[k]!=0) return false;
        for (int k=0;k<8;k++) { re[k]=0; im[k]=0; }
        FftQ16.forward8(re,im);
        for(int k=0;k<8;k++) if(re[k]!=0 || im[k]!=0) return false;
        return true;
    }
}
