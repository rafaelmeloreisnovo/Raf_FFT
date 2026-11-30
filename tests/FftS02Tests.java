import org.rafaelia.rafffft.FftSelfCheck;
public final class FftS02Tests {
    public static void main(String[] args) {
        if (!FftSelfCheck.runAll() || FftSelfCheck.PATTERNS!=4)
            throw new AssertionError("FFT_S02_FIXTURE_FAILURE");
        System.out.println("S0.2_FFT_PATTERNS=4 PASS_SCOPED");
    }
}
