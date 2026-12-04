Tech Gallery
==================

A skeleton application for Google Cloud Endpoints in Java.

## Products
- [App Engine][1]

## Language
- [Java][2]

## APIs
- [Google Cloud Endpoints][3]
- [Google App Engine Maven plugin][4]

## Prerequisites

These steps were verified on Linux (Ubuntu 24.04). On Windows the
`pom.xml` compiler path `${JAVA_HOME}\bin\javac` may not resolve.

- JDK 8 (verified with OpenJDK 8; the code targets Java 7 and the
  App Engine 1.9.27 SDK predates Java 9). Set `JAVA_HOME` to it.
- Maven 3.2.3 to 3.9 (older Maven reaches Maven Central over plain HTTP,
  which it now rejects, and Maven 4 does not run on JDK 8; verified with
  3.8.7).
- Node.js with `npx` (verified with Node 20) and Git on `PATH`, used only
  to fetch the web client's Bower dependencies (Bower clones them with Git).
- Free local ports 8080 (app) and 8000 (the dev server's Java debug agent).
  On JDK 8 the debug agent listens on all network interfaces without
  authentication, so only run the dev server on a trusted network or with
  port 8000 firewalled.

## Setup Instructions

1. As a non-root user (Bower refuses to run as root), install the web
   client's dependencies into `src/main/webapp/lib/`:

   $ (cd src/main/webapp && npx -y bower@1.8.14 install)

   The Maven build's own `npm install` / `bower install` steps pin
   Node 0.10.25 and npm 1.3.10, and that `npm install` fails, so skip them
   when running Maven (see the next step).

1. Optional step: These sub steps are not required but you need this
   if you want to have auth protected methods.

    1. Update `WEB_CLIENT_ID` in
       `src/main/java/com/ciandt/techgallery/Constants.java`
       to the web client ID you have registered in the [APIs Console][6],
       with `http://localhost:8080` added as an authorized JavaScript origin.
       The API only accepts the web and API Explorer client IDs, so the
       Android and iOS IDs there have no effect.

    1. Put the same web client ID in `clientId` in
       `src/main/webapp/js/jsUtils.js`, which the web client signs in with.

1. Run the application with

   $ mvn appengine:devserver -Dskip.installnodenpm -Dskip.npm -Dskip.bower

   and open [localhost:8080][5] to see the Tech Gallery page. Signed
   out, the page shell loads but search, the filter/sort menus and the
   date links do not work (they spin or stay empty). The technology list
   is meant to load after a Google sign-in with a `ciandt.com` account
   (checked in `src/main/webapp/js/jsUtils.js`), but that path is untested
   and may no longer work: the sign-in requests retired Google+ scopes and
   the browser API client relies on the retired Endpoints v1 discovery
   service (`localhost:8080/_ah/api/discovery/v1/apis` returns 500).
   The local datastore starts empty. The REST API is served under
   `localhost:8080/_ah/api/rest/v1/` (for example
   `localhost:8080/_ah/api/rest/v1/technology`), and the local admin
   console is at `localhost:8080/_ah/admin`. The old
   `localhost:8080/_ah/api/explorer` page redirects to Google's retired
   hosted API Explorer and no longer works.

1. Get the client library with

   $ mvn appengine:endpoints_get_client_lib -Dskip.installnodenpm -Dskip.npm -Dskip.bower

   This goal calls a Google client-library generation service that has
   been retired: it now prints `Error: 404 Not Found` and generates no
   jar, even though Maven reports `BUILD SUCCESS`.

1. Deploy your application to Google App Engine with

   $ mvn appengine:update -Dskip.installnodenpm -Dskip.npm -Dskip.bower

   This needs the `application` value in
   `src/main/webapp/WEB-INF/appengine-web.xml` set to an App Engine app ID
   you own, Google credentials for it, and the Bower dependencies from
   step 1 (the skip flags stop the build rerunning the failing legacy
   `npm install`). It is not needed to run locally. This untested goal
   uploads through Google's AppCfg tool, which Google has shut down, so it
   is expected to fail; current App Engine deploys use the `gcloud` CLI.

[1]: https://developers.google.com/appengine
[2]: http://java.com/en/
[3]: https://developers.google.com/appengine/docs/java/endpoints/
[4]: https://developers.google.com/appengine/docs/java/tools/maven
[5]: http://localhost:8080/
[6]: https://console.cloud.google.com/apis/credentials
