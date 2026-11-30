# RAF FFT S0.2 — comprovantes, memória e testes sintéticos

**Contrato:** PUBLIC_METADATA_AND_SYNTHETIC_ONLY; private_github=DENY; drive_content=DENY; claim_allowed=false.

O texto de recibo S0 colado na interface é **entrada não confiável**. O aplicativo apenas valida forma, campos e estado; sem leitura de conteúdo privado, sem armazenamento do texto original, sem verificação remota de conta e sem autenticação de provedor.

A comparação `MATCHES_LOCAL_SNAPSHOT_SCOPED` só significa igualdade entre (sequência, tip SHA-256) e o journal **da instalação local**, conferido antes do evento novo. Não prova autoria, integridade histórica contra atacante com escrita, nem valida journaling de outro APK.

O conjunto FFT contém quatro vetores sintéticos N=8 em Q16 (impulso, DC, alternância, zero). `PASS_SCOPED` não é benchmark, calibração, validação de hardware ou prova de correção em qualquer tamanho.

S0.2 usa identidade de pacote debug isolada (`.s02`) para não substituir uma possível instalação S0.1 assinada com outra chave e não perder seu journal. Recibos de S0.1 entram como observação externa, não como cadeia local autenticada.

**Gates:** fonte exata → testes Java negativos → build Android → checksum e readback de artefato → testes físicos separados. Sem segredos, espelhos privados ou publicação automática.
