# sphairas-server
This is the server and web frontend for sphairas. It is a Java application deployed in [Payara Server](https://www.payara.fish/) and running in a Docker container. 

To compile this project and build the Docker image you need build the [desktop client](https://github.com/sphairas/sphairas-desktop) first. Building the client will install the required shared libraries in your local maven repository. [iserv-login](https://github.com/sphairas/iserv-login) is also required. To build this project run `mvn` and `docker build`. 

For service API URL, TLS, and web `app-resources` deployment settings, see [Deployment configuration](docs/deployment-configuration.md).

## Development environments with Docker Compose

Compose project names select separate sets of database, application resource, and secret volumes. Create `docker.env` from `example.docker.env` and configure it for the default environment. Supply `DB_PASSWORD` there or in the shell.

To start an environment with the default settings:

```sh
docker compose -p school-a --env-file docker.env up -d
```

To override settings for another environment, create a private file such as `/path/to/school-b.env`:

```properties
SPHAIRAS_PROVIDER=school-b
OAUTH_PROVIDER_URI=https://oauth.example.org
OAUTH_CLIENT_ID=example-client
OAUTH_CLIENT_SECRET=replace-me
```

Then pass it after the base file:

```sh
docker compose -p school-b --env-file docker.env --env-file /path/to/school-b.env up -d
```

The second file overrides the first for Compose variable substitution. The Compose `environment` section explicitly passes the provider, hostname, login domain, service API URL, and OAuth settings to the app. Other app settings must also be passed through that section or a service-level `env_file`; `--env-file` alone does not pass them to the container. Shell variables take precedence over both files. Keep override files containing secrets outside the repository or explicitly ignore them.

The services use fixed host ports, so stop one environment before starting another:

```sh
docker compose -p school-a --env-file docker.env stop
```

Use the same project name to return to its existing data. `stop` and `down` preserve named volumes; `down -v` deletes them. Back up the database, application resources, and secrets together. Changing `DB_PASSWORD` does not update credentials already stored in an initialized MySQL volume.
