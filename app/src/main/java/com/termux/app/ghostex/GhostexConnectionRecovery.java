package com.termux.app.ghostex;

import androidx.annotation.Nullable;

public final class GhostexConnectionRecovery {

    private GhostexConnectionRecovery() {}

    /*
    CDXC:AndroidConnectionRecovery 2026-05-17-13:33:
    Password recovery is not only a reconnect concern. Remote session actions,
    project actions, rename, and machine checks all run through SSH and should
    route missing/rejected credential failures to the same password prompt.

    CDXC:AndroidConnectionRecovery 2026-05-17-14:04:
    Host-key mismatch recovery is machine-specific. When Check connection sees
    that error, prompt for the selected target's saved SSHJ host-key reset
    instead of leaving users to find the Host key action manually.
    */
    public static boolean shouldPromptForPassword(@Nullable String errorMessage) {
        if (errorMessage == null) return false;
        /*
        CDXC:AndroidAutoClose 2026-06-29-01:30:
        GhostexSshTransport.openAuthenticatedClient throws "SSH needs a saved
        password until app-owned key auth is added." when the machine has
        savePassword=false and no process-only password is cached. The original
        pattern check did not match this message, so the password recovery
        prompt never appeared after a relaunch — the SSH failure cleared the
        notification inventory and the service self-stopped before the user
        could enter a password. Match the actual thrown message here.
        */
        return errorMessage.contains("SSH needs a key or password") ||
            errorMessage.contains("SSH needs a saved password") ||
            errorMessage.contains("SSH rejected");
    }

    public static boolean shouldPromptForHostKeyReset(@Nullable String errorMessage) {
        if (errorMessage == null) return false;
        return errorMessage.contains("SSH host key verification failed");
    }

}
