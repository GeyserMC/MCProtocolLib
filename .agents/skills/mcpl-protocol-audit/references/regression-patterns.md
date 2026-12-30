# Choose an input that exposes the difference

| Risk | Probe |
| --- | --- |
| Swapped fields | Set only the left paddle, then only the right. Inspect which argument the receiver uses. |
| [Sentinel values](https://github.com/GeyserMC/MCProtocolLib/pull/974) | Compare a normal inventory slot and the outside slot (`-999`) for each relevant action. |
| [Rounding and signedness](https://github.com/GeyserMC/MCProtocolLib/pull/976) | Try a small negative angle and values on both sides of a packing boundary. Compare floor with truncation. |
| [Optional IDs](https://github.com/GeyserMC/MCProtocolLib/pull/948) | Try absence, the first valid ID, and a multi-byte VarInt. Inspect the following field for misalignment. |
| [Absent and empty lists](https://github.com/GeyserMC/MCProtocolLib/pull/1000) | Start with existing icons. Compare an omitted update with an explicit empty list. |
| [Obsolete semantics](https://github.com/GeyserMC/MCProtocolLib/pull/998) | Vary the event parameter. Check where the server decides to send the event and whether the client uses the parameter. |
| [Empty payloads](https://github.com/GeyserMC/MCProtocolLib/pull/1008) | Send an empty update for a nonzero section. Check which coordinates survive without entries. |
| [Collection counts](https://github.com/GeyserMC/MCProtocolLib/pull/1037) | Include a skipped entry between two valid entries. Compare the encoded count with the elements the reader consumes. |
| [Ignored parameters](https://github.com/GeyserMC/MCProtocolLib/pull/1017) | Try clone buttons 0, 1, 2 and both signed byte extremes. Compare the handler's action with the byte a proxy forwards. |
| [Fallback values](https://github.com/GeyserMC/MCProtocolLib/pull/996) | Try spark axes 0 through 2, then -1 and 3. Check whether both outliers produce unrestricted sparks and which value the writer emits. |
| [Exact matches](https://github.com/GeyserMC/MCProtocolLib/pull/1003) | Compare demo hint 101 with 101.5. Check whether converting to an integer first turns an unknown hint into a valid one. |
| [Numeric flags](https://github.com/GeyserMC/MCProtocolLib/pull/1011) | Compare a missing decoration, zero, and a nonzero fraction. Inspect both the resulting style and the tag type written back. |
| [Optional colors](https://github.com/GeyserMC/MCProtocolLib/pull/965) | Compare absence and an explicit -1 before and after a builder copy. Check equality and the presence flag independently. |
| [Forwarded demo hints](https://github.com/GeyserMC/MCProtocolLib/pull/1003) | Forward 101.5 and 105. Check that neither becomes zero, which opens the welcome screen. |
