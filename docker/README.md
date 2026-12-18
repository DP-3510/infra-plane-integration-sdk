# infra-plane-integration-sdk docker assets

This is a library SDK; it ships no containers. Container images and deployment
environment templates for the DP-3510 ecosystem are maintained in the
`docker-images` repository.

The one exception is `env-presets/`: ready-to-deploy `.env` presets covering
only the SDK's own L1 env surface (infrastructure connection + SDK secrets).
See `env-presets/README.md` for the preset catalog and deploy instructions.
Core module env vars remain core's responsibility (`core/docker/java-21/core-env/`).
