# Delivery decisions

Complete these notes during the laboratory.

## Image

- Why is the build stage separate from the runtime stage?
- Why does the runtime process use a non-root account?
- What data must never be copied into the image?

## Configuration

- Which values vary by environment?
- Which values are safe in ordinary environment or deployment configuration?
- Where would confidential values be stored?

## Pipeline

- Which events run verification only?
- Which events are allowed to publish an image?
- Which image identifier would be promoted to production: a mutable tag or a digest?

## Delivery evidence and rollback

- Which commit or branch triggered the verified workflow?
- What image name, tag, and digest identify the release?
- Which runtime configuration values were supplied by Compose?
- What proves that the application is ready?
- Which log entry would help confirm the deployed version?
- What would trigger a rollback?
- Which previous known-good image identifier would be restored?
- How would the restored service be verified?
