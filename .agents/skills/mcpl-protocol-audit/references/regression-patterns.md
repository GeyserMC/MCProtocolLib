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
