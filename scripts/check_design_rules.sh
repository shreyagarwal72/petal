#!/bin/sh
# Fails CI when design.md rules are violated: outlined components, raw M3 sheets/dialogs outside the
# wrapper files, or stock M3 buttons that bypass the glass-aware ui.kit.
# Usage: scripts/check_design_rules.sh  (run from the repo root)
SRC=app/src
fail=0
WRAPPERS='ui/containment/PetalTransientSurfaces.kt|ui/kit/PetalKit.kt'

hits=$(grep -rnE --include=*.kt '(^|[^A-Za-z.])(OutlinedTextField|OutlinedCard|OutlinedIconButton)\(|androidx\.compose\.material3\.(OutlinedTextField|OutlinedCard|OutlinedButton)' $SRC | grep -vE "$WRAPPERS")
if [ -n "$hits" ]; then echo "Outlined M3 components are not allowed:"; echo "$hits"; fail=1; fi

hits=$(grep -rnE --include=*.kt '(^|[^A-Za-z.])ModalBottomSheet\(|material3\.ModalBottomSheet\(' $SRC | grep -vE "$WRAPPERS|compose/menu/PetalPagePreviewBridge.kt")
if [ -n "$hits" ]; then echo "Use PetalSheet instead of ModalBottomSheet:"; echo "$hits"; fail=1; fi

hits=$(grep -rnE --include=*.kt '(^|[^A-Za-z.])(AlertDialog|BasicAlertDialog)\(|material3\.(Basic)?AlertDialog\(' $SRC | grep -vE "$WRAPPERS|fun ")
if [ -n "$hits" ]; then echo "Use PetalAlertDialog / PetalMaterialAlertDialog / PetalDialog / PetalDialogFrame:"; echo "$hits"; fail=1; fi

hits=$(grep -rnE --include=*.kt '(^|[^A-Za-z.])(DropdownMenu|DropdownMenuItem|SuggestionChip|AssistChip)\(' $SRC | grep -vE "$WRAPPERS|ui/containment/PetalContainment.kt|fun ")
if [ -n "$hits" ]; then echo "Use PetalPopupMenu / PetalPopupMenuItem / PetalSuggestionChip / PetalAssistChip:"; echo "$hits"; fail=1; fi

exit $fail
