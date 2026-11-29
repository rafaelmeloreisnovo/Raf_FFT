package org.rafaelia.rafffft;

import java.util.HashMap;
import java.util.Map;

/** Bounded untrusted S0 metadata receipt parser. A match is NOT remote attestation. */
public final class ReceiptAuditS0 {
    private static final String HEADER = "RAFAELIA_RAF_FFT_S0";
    private static final int LIMIT = 2048;
    private ReceiptAuditS0() {}
    public static final class Result {
        public final String state;
        public final String eventCode;
        public final long observedSequence;
        private Result(String state, String eventCode, long observedSequence) {
            this.state = state; this.eventCode = eventCode; this.observedSequence = observedSequence;
        }
    }
    private static Result deny() { return new Result("DENY_INVALID_RECEIPT", "DENY_RECEIPT_INPUT", -1); }
    private static boolean exact(Map<String, String> m, String k, String val) {
        return val.equals(m.get(k));
    }
    public static Result inspect(String raw, long localSequence, String localTip) {
        if (raw == null || raw.isEmpty() || raw.length() > LIMIT) return deny();
        for (int i=0;i<raw.length();i++) {
            char c=raw.charAt(i);
            if (c>0x7e || (c<0x20 && c!='\n')) return deny();
        }
        String[] lines=raw.split("\n",-1);
        if (lines.length != 9 || !HEADER.equals(lines[0]) || !lines[8].isEmpty()) return deny();
        Map<String,String> values=new HashMap<>();
        for(int i=1;i<=7;i++) {
            String row=lines[i];
            int sep=row.indexOf('=');
            if(sep<=0 || sep!=row.lastIndexOf('=')) return deny();
            String k=row.substring(0,sep),v=row.substring(sep+1);
            if(values.put(k,v)!=null) return deny();
        }
        if (values.size()!=7 || !exact(values,"scope","PUBLIC_METADATA_AND_SYNTHETIC_ONLY")
            || !exact(values,"private_github","DENY") || !exact(values,"drive_content","DENY")
            || !exact(values,"account_identity","TOKEN_VAZIO") || !exact(values,"claim_allowed","false")) return deny();
        String seq=values.get("journal_sequence"),tip=values.get("journal_sha256_chain_tip");
        if(seq==null || !seq.matches("0|[1-9][0-9]{0,17}")
            ||tip==null || !tip.matches("[0-9a-f]{64}")) return deny();
        long n;
        try { n=Long.parseLong(seq); }
        catch(NumberFormatException ex) { return deny(); }
        if(n<0) return deny();
        // A same-installation match is strictly a state comparison, not historical chain proof.
        if(n==localSequence && tip.equals(localTip))
            return new Result("MATCHES_LOCAL_SNAPSHOT_SCOPED","OBSERVED_RECEIPT_LOCAL_MATCH",n);
        return new Result("STRUCTURE_VALID_EXTERNAL_UNVERIFIED","OBSERVED_RECEIPT_SHAPE_ONLY",n);
    }
}
