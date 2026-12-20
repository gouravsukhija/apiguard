# Security policy

Security fixes target the current main branch during the source preview.

## Report privately

Use **Security ? Report a vulnerability** if GitHub offers private reporting. Otherwise contact the repository owner through a private channel listed on their GitHub profile. If no private channel is available, request one in an issue without describing the vulnerability or attaching data.

Include the revision, environment, affected interface, expected result and a minimal synthetic reproducer. Remove private contracts, credentials, personal information and raw reports. Avoid testing production services.

## Trust boundaries

- Prefer the offline CLI or a resource-limited container for untrusted contracts. The HTTP server has no built-in authentication. Keep it on a trusted local interface.
- Each contract is limited to 2 MiB, 64 collection levels and 100,000 YAML parser events. The request envelope is limited to 6 MiB. These bounds do not guarantee a fixed CPU or memory cost.
- Use local component references only. External resolution is disabled. The browser demo sends both specifications to its local API and stores them in browser session storage for the source viewer. Close the tab and clear site data on shared devices. The Monaco editor may load browser assets over the network.
- Treat results as sensitive. Optional source inclusion embeds complete inputs. Open HTML only from trusted runs. Never host untrusted reports on an authenticated origin.
- Keep workflow permissions read-only. Do not run contributor-controlled code with release credentials. The verification workflow scans history and the image on the runner.
