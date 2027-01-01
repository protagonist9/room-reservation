# Release and rollback

## Release

A tag starts the release workflow. It tests again, publishes a container image and creates a GitHub release. Nothing is published if a test fails.

```
git switch main
git pull
git tag v1.0.0
git push origin v1.0.0
```

## Run a released version

Create `.env` first, as described in [deployment.md](deployment.md). Replace `OWNER/REPO` with the repository name in lowercase. In PowerShell:

```
$env:APP_IMAGE = "ghcr.io/OWNER/REPO:v1.0.0"
docker compose up -d --no-build
```

Then run the smoke test in Git Bash:

```
bash scripts/smoke-test.sh
```

For a private repository, run `docker login ghcr.io` first.

## Back up before every upgrade

A backup only helps a rollback if it was taken **before** the newer release ran. It contains user data, so never commit it.

```
docker compose exec db pg_dump -U rooms --clean --if-exists -f /tmp/backup.sql rooms
docker compose cp db:/tmp/backup.sql ../rooms-backup.sql
```

## Roll back

1. Write down the start time for NFR-05.
2. Check the known limit below.
3. Set `APP_IMAGE` to the earlier version and run the same `docker compose up` command.
4. Run the smoke test and write down the end time.

**Data.** Going back to an old image does not undo database migrations. Our policy is that a migration may only add things, so the older release can run on the newer schema.

**Known limit.** Releases before CR-002 do not know the statuses Pending and Rejected. If such reservations exist, the older release fails when it reads them. Count them before rolling back past CR-002:

```
docker compose exec db psql -U rooms -c "select status, count(*) from reservations group by status"
```

- **Pending:** cancel these requests in the newer release.
- **Rejected:** they cannot be cancelled. Restore the backup from before the upgrade. Everything stored since then is lost.

```
docker compose stop app
docker compose cp ../rooms-backup.sql db:/tmp/backup.sql
docker compose exec db psql -U rooms -v ON_ERROR_STOP=1 -1 -f /tmp/backup.sql
```

## Rehearsal record

| Date | From | To | Start | End | Smoke test | Done by |
|---|---|---|---|---|---|---|
| 2027-01-01 | v1.0.0 | v0.2.0 | 18:05:44 | 18:05:56 | Passed | Ahmet |
