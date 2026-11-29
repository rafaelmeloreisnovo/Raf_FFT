import org.rafaelia.rafffft.ReceiptAuditS0;

public final class ReceiptAuditS02Tests {
    private static int checks=0;
    private static final String TIP="a".repeat(64); // synthetic, not a device receipt
    private static final String INPUT="RAFAELIA_RAF_FFT_S0\n"
        +"scope=PUBLIC_METADATA_AND_SYNTHETIC_ONLY\nprivate_github=DENY\n"
        +"drive_content=DENY\naccount_identity=TOKEN_VAZIO\n"
        +"journal_sequence=51\njournal_sha256_chain_tip="+TIP+"\nclaim_allowed=false\n";
    private static void yes(boolean ok, String id) { checks++; if(!ok)throw new AssertionError(id); }
    private static void bad(String raw,String id) {
        ReceiptAuditS0.Result r=ReceiptAuditS0.inspect(raw,51,TIP);
        yes(r.state.equals("DENY_INVALID_RECEIPT"),id);
    }
    public static void main(String[] args) {
        ReceiptAuditS0.Result r=ReceiptAuditS0.inspect(INPUT,51,TIP);
        yes(r.state.equals("MATCHES_LOCAL_SNAPSHOT_SCOPED"),"match_only_local");
        yes(r.eventCode.equals("OBSERVED_RECEIPT_LOCAL_MATCH"),"event_local");
        r=ReceiptAuditS0.inspect(INPUT,52,TIP);
        yes(r.state.equals("STRUCTURE_VALID_EXTERNAL_UNVERIFIED"),"external_seq");
        r=ReceiptAuditS0.inspect(INPUT,51,"0".repeat(64));
        yes(r.state.equals("STRUCTURE_VALID_EXTERNAL_UNVERIFIED"),"external_tip");
        yes(r.observedSequence==51,"parsed_seq");
        bad(INPUT.replace("private_github=DENY","private_github=ALLOW"),"private");
        bad(INPUT.replace("drive_content=DENY","drive_content=ALLOW"),"drive");
        bad(INPUT.replace("claim_allowed=false","claim_allowed=true"),"claim");
        bad(INPUT.replace("account_identity=TOKEN_VAZIO","account_identity=EXPLICIT"),"identity");
        bad(INPUT.replace("journal_sequence=51","journal_sequence=051"),"leading_zero");
        bad(INPUT.replace("journal_sequence=51","journal_sequence=9223372036854775808"),"overflow");
        bad(INPUT.replace(TIP,TIP.toUpperCase()),"uppercase_hash");
        bad(INPUT.replace(TIP,TIP.substring(1)),"hash_length");
        bad(INPUT.replace("scope=PUBLIC_METADATA_AND_SYNTHETIC_ONLY","scope=PRIVATE"),"scope");
        bad(INPUT.replace("claim_allowed=false\n","claim_allowed=false\naccount_identity=TOKEN_VAZIO\n"),"duplicate_key");
        bad(INPUT.replace("claim_allowed=false\n","claim_allowed=false\nunknown=1\n"),"extra_key");
        bad(INPUT.replace("=DENY","==DENY"),"multiple_equals");
        bad(INPUT.replace("\n","\r\n"),"crlf");
        bad(INPUT.replace("RAFAELIA_RAF_FFT_S0","RAFAELIA_RAF_FFT_S1"),"header");
        bad(INPUT+"x", "trailing_extra");
        bad(INPUT.repeat(70), "limit");
        bad("", "empty");
        bad("token=synthetic_placeholder", "secret");
        System.out.println("S0.2_RECEIPT_CHECKS="+checks+" PASS_SCOPED");
    }
}
