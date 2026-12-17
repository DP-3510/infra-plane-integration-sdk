package io.github.dp3510.infra_plane_integration_sdk;
// java
import java.util.Set;
// mvn
// core
import io.github.dp3510.core.interfaces.environment.LxSecretStoreInt;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;

// test stub: delegates every operation to a real secret store except put,
// which always fails so secret-store result checks can be exercised
public class FailingPutSecretStore implements LxSecretStoreInt {

    private final LxSecretStoreInt delegate;

    public FailingPutSecretStore(
        LxSecretStoreInt delegate
    ) {
        this.delegate = delegate;
    }

    LxSecretStoreInt getDelegate() {
        return this.delegate;
    }

    @Override
    public ProcessingResult<Boolean> put(
        String key,
        char[] secret
    ) {
        return ProcessingResult.error(LogStatus.ERROR, "Put is disabled in the failing put secret store stub.");
    }

    @Override
    public boolean exist(
        String key
    ) {
        return this.delegate.exist(key);
    }

    @Override
    public ProcessingResult<char[]> get(
        String key
    ) {
        return this.delegate.get(key);
    }

    @Override
    public ProcessingResult<Boolean> remove(
        String key
    ) {
        return this.delegate.remove(key);
    }

    @Override
    public Set<String> keySet() {
        return this.delegate.keySet();
    }

    @Override
    public void clear() {
        this.delegate.clear();
    }

    @Override
    public void use(
        String key,
        SecretAction action
    ) {
        this.delegate.use(key, action);
    }

    @Override
    public void useAndClear(
        String key,
        SecretAction action
    ) {
        this.delegate.useAndClear(key, action);
    }
}
