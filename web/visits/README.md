# AntCalc statistics

The Android counter runs in GitHub Direct release builds. The handbook counter
runs in indexable handbook builds. Both send empty POST requests to the AntCalc
origin. The website sends one event per visible document. The Android limit is
one attempt per local installation per Moscow calendar day when its active
network is validated. Daily event totals are separate. The cumulative total
counts a public IP address once across both channels. The same keyed
fingerprints are used for both channels, without per-address dates or channel
history. Existing Android fingerprints carry forward. The earlier handbook
daily totals cannot reconstruct historic unique addresses.

The collector uses Python 3 and SQLite. Install `visits.py` at
`/opt/antcalc-visits/visits.py`, readable by the service account. Provision a
root-owned, mode-0600 32-byte random key at `/etc/antcalc-visits/ip-key` before
starting the systemd unit. Preserve the same key with the database; a changed
key prevents service startup. Use private backups for both.

Include `nginx-http.conf` in the nginx HTTP context and `nginx-location.conf`
only in the AntCalc HTTPS virtual host. The unit shares its Unix socket with
the nginx worker group `www-data`. The visit routes only accept requests
arriving through the local trusted HTTPS ingress socket, using the address
supplied by the ingress in PROXY protocol. Publish the
bilingual privacy policy and verify the live routes before releasing clients.

Run the owner report from the server with access to the private state directory.

```sh
sudo python3 /opt/antcalc-visits/visits.py --db /var/lib/antcalc-visits/counts.sqlite3 report
```

The report contains separate first counted dates, daily accepted Android
launches, the cumulative distinct IP total across both channels, the first
Moscow date with a counted handbook IP, and daily handbook visits.
Keep this command and database off the public web root. Check service health
through systemd and inspect aggregate logs without logging request addresses.
