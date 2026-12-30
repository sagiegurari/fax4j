# fax4j

[![Maven Version](https://img.shields.io/maven-central/v/net.sf.fax4j/fax4j.svg)](https://central.sonatype.com/artifact/net.sf.fax4j/fax4j)
[![CI](https://github.com/sagiegurari/fax4j/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/sagiegurari/fax4j/actions/workflows/ci.yml)
[![License](https://img.shields.io/github/license/sagiegurari/fax4j.svg?style=flat)](https://github.com/sagiegurari/fax4j/blob/master/LICENSE.txt)

> Java fax library.

## Introduction

The [fax4j](http://sagiegurari.github.io/fax4j/) is a Java fax library.
<br>
This library enables Java applications to invoke fax actions such as submitting fax jobs.
<br>
You can get the latest version from <a href="https://github.com/sagiegurari/fax4j/releases/latest">here</a> - pick the fax4j-[version number]-full.zip to get the binary distribution with all dependencies and documents.

Or if you are using maven, simply add the following to your pom.xml:

```xml
<dependency>
  <groupId>net.sf.fax4j</groupId>
  <artifactId>fax4j</artifactId>
  <version>0.46.0</version>
</dependency>
```

## Features

The fax4j provides a standard and consistent faxing API to enable invoking the different fax actions from Java applications.<br>
The fax4j library enables to integrate with fax services via many different SPI (service provider interface) implementations.<br>
Currently fax4j supports the following implementations:

* Windows native fax API (requires windows fax/tapi component installed)
* Windows COM fax API (via VBS called from the Java layer, requires windows fax/tapi component installed)
* Email (via email servers that enable to send fax message based on incoming email messages) including built-in support for many of the leading vendors.
* HTTP
* External Processes
* Linux native fax API (requires linux efax utility)
* macOS CUPS IPP FaxOut queue (requires a separately configured, compatible fax queue)
* HylaFax (via gnu-hylafax library)

And more...
<br>
<br>
The macOS SPI submits `lp -d <fax-queue> -o phone=<number> -- <file>` as separate arguments. The queue must support IPP FaxOut and the `phone` option; this is not guaranteed by macOS or ordinary printers. The [CUPS IPP backend](https://github.com/apple/cups/blob/master/backend/ipp.c) maps `phone` to a FaxOut destination, but [options vary by printer](https://github.com/apple/cups/blob/master/doc/help/options.html). Verify the queue and driver with the device vendor before use. A successful command only confirms queue acceptance, not delivery. Recipient names are not sent. The configured command must be one executable, and each configured parameter must be one argument; multi-token values are no longer supported. This changes the legacy command and bypasses the custom process executor for this SPI; use a vendor-specific integration or fax service when FaxOut is unavailable.

<br>
In addition the fax4j library also provides the fax bridge API which is a context specific faxing API.<br>
The fax bridge enables to transform emails servers, web servers and more into an online fax service.<br>
The [x2fax](https://github.com/sagiegurari/x2fax) sub project provides a set of standalone servers and deployable components which enable to provide x2fax services out of the box.<br>
The [x2fax](https://github.com/sagiegurari/x2fax) contains built-in email component to enhance email servers to provide email2fax services and HTTP servers and WARs to convert any Java web server into a web2fax bridge.

## Example Usage

```java
//get new instance of a fax client (based on internal + external fax4j.properties file data)
FaxClient faxClient=FaxClientFactory.createFaxClient();

//create a new fax job
FaxJob faxJob=faxClient.createFaxJob();

//set fax job values
faxJob.setFile(new File("./my_document.txt"));
faxJob.setPriority(FaxJobPriority.HIGH_PRIORITY);
faxJob.setTargetAddress("555-555");
faxJob.setTargetName("YourName");
faxJob.setSenderEmail("myemail@mycompany.com");
faxJob.setSenderName("MyName");

//submit fax job
faxClient.submitFaxJob(faxJob);

//print submitted fax job ID (may not be supported by all SPIs)
System.out.println("Fax job submitted, ID: "+faxJob.getID());
```

You can see more examples and a tutorial at: [javadocs](https://sagiegurari.github.io/fax4j/apidocs/overview-summary.html#overview_description)

## Building from Sources

Building requires Java 17 or newer and Maven. On Windows, install CMake and Visual Studio 2022 with the C++ desktop workload, then run `build_windows.bat`. Maven builds the JNI DLL for both `x64` and `Win32` using the Visual Studio 17 2022 generator and Release configuration. The native builds use the static MSVC runtime.

The jar contains `org/fax4j/spi/windows/native/windows/x86_64/fax4j.dll` and `org/fax4j/spi/windows/native/windows/x86/fax4j.dll`. The Windows executable remains Win32 and uses the Win32 DLL.
When JNI is enabled, fax4j first tries the JVM's `java.library.path`, then extracts the bundled DLL matching `os.arch`. Unsupported platforms and load failures are logged before falling back to the executable.

### Publishing

The Publish workflow stages releases to the Maven Central Portal with automatic publication disabled; release the validated deployment manually in the Portal. Configure the `release` GitHub environment and these secrets:

* `CENTRAL_USERNAME` and `CENTRAL_PASSWORD`: the username and password from a Central Portal user token, replacing `nexus_username` and `nexus_password`.
* `MAVEN_GPG_PRIVATE_KEY`: the ASCII-armored private signing key.
* `MAVEN_GPG_PASSPHRASE`: its passphrase.

Register the signing public key with a public keyserver and configure the Portal namespace before publishing. The Windows job builds both native DLLs and the Win32 executable and passes them to the Linux release job, which verifies that all three are present in the signed main jar before deployment.

To check packaging and signing without uploading or Central credentials, place the Windows-built files in a directory outside `target`, with `fax4j.exe`, `native/windows/x86/fax4j.dll`, and `native/windows/x86_64/fax4j.dll` relative to that directory. Configure a local GPG signing key and agent, then run:

```sh
mvn -B -Prelease -Dfax4j.native.dir=/absolute/path/to/native-files clean verify
```

This command does not deploy; it does not validate the bundle with the Portal.

### Help Needed

At this time, I have limited ability to fully test this library and only tests that are running in the [appveyor build](https://ci.appveyor.com/project/sagiegurari/fax4j) are validating the library to ensure it is working properly.

While at the past I would run additional local tests, I have no such capability at the moment, so I'll be very happy to get any feedback that the library still works for every new release and on what platform it was tested.

## Road Map

This project started at 2009 and was hosted originally on sourceforge (This is also the reason why the groupId starts with net.sf).

Currently this library is in maintenance mode and no future development is currently being planned.

However, any PR will be reviewed and merged if it passes all validations.

For historical forum posts which are not in github please see the original sourceforge project discussion page.

## License

The fax4j library is distributed under the "The Apache Software License, Version 2.0" license which means that it is possible to distribute this library also in commercial closed source products.

## Change Log

See [Change Log](https://sagiegurari.github.io/fax4j/changes-report.html) for full report.
