#!/usr/bin/env bash
# KibSimManager package scaffold
# Run from the app's Android Studio project root (where settings.gradle.kts lives).
set -euo pipefail

BASE="app/src/main/java/kib/dev/simmanager"
PKG="kib.dev.simmanager"

if [ ! -d "app/src/main/java" ]; then
  echo "Run this from the KibSimManager project root (app/src/main/java not found)."
  exit 1
fi

mkdir -p "$BASE"

# --- directories ---
DIRS=(
  "core/common"
  "core/ui/components"
  "core/ui/theme"
  "core/util"
  "sim/data/datasource"
  "sim/data/local"
  "sim/data/model"
  "sim/data/repository"
  "sim/domain/model"
  "sim/domain/repository"
  "sim/domain/usecase"
  "sim/presentation/dashboard"
  "sim/presentation/contactlist"
  "sim/presentation/editcontact"
  "sim/presentation/copywizard"
  "sim/presentation/permission"
  "sim/presentation/settings"
  "navigation"
  "di"
)
for d in "${DIRS[@]}"; do
  mkdir -p "$BASE/$d"
done

# --- helper: create a stub .kt file with correct package + class, only if absent ---
stub() {
  local relpath="$1"      # e.g. core/common/Result.kt
  local pkgsuffix="$2"    # e.g. core.common
  local filename
  filename="$(basename "$relpath" .kt)"
  local target="$BASE/$relpath"
  if [ -f "$target" ]; then
    echo "skip (exists): $relpath"
    return
  fi
  cat > "$target" << KOTLIN_EOF
package ${PKG}.${pkgsuffix}

// TODO: implement ${filename}
KOTLIN_EOF
  echo "created: $relpath"
}

# --- app-level ---
stub "SimManagerApp.kt" ""

# --- core ---
stub "core/common/Result.kt" "core.common"
stub "core/common/Constants.kt" "core.common"
stub "core/common/Extensions.kt" "core.common"
stub "core/ui/components/SimContactRow.kt" "core.ui.components"
stub "core/ui/components/SimStorageCard.kt" "core.ui.components"
stub "core/ui/components/EmptyState.kt" "core.ui.components"
stub "core/ui/components/PermissionBanner.kt" "core.ui.components"
stub "core/util/PermissionHandler.kt" "core.util"
stub "core/util/SimCardDetector.kt" "core.util"

# --- sim: data ---
stub "sim/data/datasource/SimPhonebookSource.kt" "sim.data.datasource"   # API 31+, SimPhonebookContract
stub "sim/data/datasource/IccProviderSource.kt" "sim.data.datasource"    # fallback, content://icc/adn
stub "sim/data/local/SimContactDao.kt" "sim.data.local"
stub "sim/data/local/SimContactEntity.kt" "sim.data.local"
stub "sim/data/local/SimDatabase.kt" "sim.data.local"
stub "sim/data/model/SimCardInfo.kt" "sim.data.model"
stub "sim/data/model/SimContact.kt" "sim.data.model"
stub "sim/data/model/SimContactRaw.kt" "sim.data.model"
stub "sim/data/repository/SimContactRepositoryImpl.kt" "sim.data.repository"

# --- sim: domain ---
stub "sim/domain/model/SimCapability.kt" "sim.domain.model"
stub "sim/domain/repository/SimContactRepository.kt" "sim.domain.repository"
stub "sim/domain/usecase/GetSimCardsUseCase.kt" "sim.domain.usecase"
stub "sim/domain/usecase/GetSimContactsUseCase.kt" "sim.domain.usecase"
stub "sim/domain/usecase/GetSimCapabilityUseCase.kt" "sim.domain.usecase"
stub "sim/domain/usecase/SaveSimContactUseCase.kt" "sim.domain.usecase"
stub "sim/domain/usecase/DeleteSimContactUseCase.kt" "sim.domain.usecase"
stub "sim/domain/usecase/CopyToSimUseCase.kt" "sim.domain.usecase"
stub "sim/domain/usecase/DetectDuplicatesUseCase.kt" "sim.domain.usecase"

# --- sim: presentation ---
stub "sim/presentation/dashboard/DashboardScreen.kt" "sim.presentation.dashboard"
stub "sim/presentation/dashboard/DashboardViewModel.kt" "sim.presentation.dashboard"
stub "sim/presentation/dashboard/DashboardUiState.kt" "sim.presentation.dashboard"
stub "sim/presentation/contactlist/ContactListScreen.kt" "sim.presentation.contactlist"
stub "sim/presentation/contactlist/ContactListViewModel.kt" "sim.presentation.contactlist"
stub "sim/presentation/contactlist/ContactListUiState.kt" "sim.presentation.contactlist"
stub "sim/presentation/editcontact/EditContactScreen.kt" "sim.presentation.editcontact"
stub "sim/presentation/editcontact/EditContactViewModel.kt" "sim.presentation.editcontact"
stub "sim/presentation/editcontact/EditContactUiState.kt" "sim.presentation.editcontact"
stub "sim/presentation/copywizard/CopyWizardScreen.kt" "sim.presentation.copywizard"
stub "sim/presentation/copywizard/CopyWizardViewModel.kt" "sim.presentation.copywizard"
stub "sim/presentation/copywizard/CopyWizardUiState.kt" "sim.presentation.copywizard"
stub "sim/presentation/permission/PermissionRationaleScreen.kt" "sim.presentation.permission"
stub "sim/presentation/permission/PermissionViewModel.kt" "sim.presentation.permission"
stub "sim/presentation/settings/SettingsScreen.kt" "sim.presentation.settings"
stub "sim/presentation/settings/SettingsViewModel.kt" "sim.presentation.settings"
stub "sim/presentation/settings/GeekModePanel.kt" "sim.presentation.settings"

# --- navigation ---
stub "navigation/SimNavHost.kt" "navigation"
stub "navigation/Routes.kt" "navigation"
stub "navigation/NavigationArgs.kt" "navigation"

# --- di ---
stub "di/AppModule.kt" "di"

# --- migrate existing theme files (ui/theme -> core/ui/theme) ---
OLD_THEME="$BASE/ui/theme"
NEW_THEME="$BASE/core/ui/theme"
if [ -d "$OLD_THEME" ]; then
  for f in Color.kt Shape.kt Theme.kt Type.kt; do
    if [ -f "$OLD_THEME/$f" ] && [ ! -f "$NEW_THEME/$f" ]; then
      git mv "$OLD_THEME/$f" "$NEW_THEME/$f" 2>/dev/null || mv "$OLD_THEME/$f" "$NEW_THEME/$f"
      echo "moved: ui/theme/$f -> core/ui/theme/$f"
    fi
  done
  rmdir "$OLD_THEME" "$BASE/ui" 2>/dev/null || true
  echo ""
  echo "NOTE: update the 'package' line in each moved theme file to:"
  echo "  package ${PKG}.core.ui.theme"
  echo "Then update scripts/generate-android-theme.mjs output path and regenerate."
fi

echo ""
echo "Scaffold complete."
