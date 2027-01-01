# Free creation-evidence protocol

AIO — https://aio.sdev.ch/ · aio@sdev.ch.

Evidence is not registration. Use exact immutable Git revisions and
SHA-256 digests of the source and original logo artwork. The evidence
workflow creates a manifest containing no private identity or secret,
then requests a free OpenTimestamps proof from public calendars. It
uploads the manifest and proof for retrieval; it does not spend funds or
publish the civil identity. An initial proof may still be pending Bitcoin
confirmation. Download and keep the manifest and its .ots file privately
before the artifact expires. A failed or pending request is not a verified
blockchain timestamp.

Verify/upgrade with the official client:
`ots upgrade evidence.json.ots`
`ots verify evidence.json.ots`
or https://opentimestamps.org/ . Full verification may require access to
a trusted Bitcoin node. Keep exact source snapshots and release digests;
retain the original proof files and private evidence connecting AIO to
the author. This only supports existence by a date; it does not prove
ownership, originality, a patent, trademark clearance or exclusivity.

Public source baseline: 31a1960a0c3c65a7589d1e09d1977fd2ded7f2b5.
Experimental Connect baseline: 44b56acebfe60b7a480f337f3f5d42c9c7888615.

The bilingual [creation and identity record](CREATION-RECORD.md) includes the exact product name, proposed verb and definition, signatures, original logo and product philosophy. The evidence artifact includes exact reference-file copies as well as their hashes; retain all files together. The original evidence run 53197578340 remains a separate historical record.
