FROM mcr.microsoft.com/devcontainers/java:1-21-bookworm

# The upstream image ships a Yarn apt source whose GPG key has expired,
# which makes every `apt-get update` (including devcontainer features) fail.
# Remove the broken source list before features run.
RUN rm -f /etc/apt/sources.list.d/yarn.list /etc/apt/trusted.gpg.d/yarn-keyring.gpg || true
