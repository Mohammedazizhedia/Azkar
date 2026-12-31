# Icon token and artwork replacement contract

## Canonical source
- Kotlin IDs: `AzkarIconTokens.kt`
- Semantic metadata: `AzkarIconCatalog.kt`
- Drawable binding: `AzkarIconResolver.kt`

## Stable contract
Every icon has one permanent semantic ID. Screens and settings refer to that ID, never to a drawable filename. The resolver is the only place that maps IDs and visual styles to Android resources.

Visual styles are:
- `REFINED_LINE`
- `FILLED`
- `SUBTLE_3D`

## Temporary artwork status
The repository currently contains a partial set of temporary vectors. Some semantic icons have only one actual visual treatment, so the resolver deliberately falls back to an available resource rather than referencing a missing drawable. Do not describe all three treatments as visually complete yet.

## Replacing artwork when the final pack arrives
1. Match each delivered asset to the existing token ID.
2. Replace or add drawable resources.
3. Change only the mapping in `AzkarIconResolver.kt` when resource names change.
4. Keep all `AzkarIconTokens` values unchanged.
5. Verify every ID resolves in all styles and verify the three style resources are distinct wherever the pack supplies distinct designs.
6. Keep legacy drawable resources until a full usage audit proves they are unused.

## Naming
Resource names are implementation details. Semantic IDs are the public contract. A future pack may change XML filenames without changing screen code.
