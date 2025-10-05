
# RTC-Chat
RTC-Chat is a backend server for a browser-based video chat application. It implements a Selective Forwarding Unit (SFU) style architecture, enabling group call video streaming.
The server is compatible with major browsers, using the built-in [WebRTC](https://en.wikipedia.org/wiki/WebRTC) protocols.

## Features

The whole system is a hobby project, a WebRTC learning experience, and a work in progress.  
Here's a selection of things that work:
- Establish a full WebRTC connection using [STUN](https://en.wikipedia.org/wiki/STUN)/[TURN](https://en.wikipedia.org/wiki/Traversal_Using_Relays_around_NAT)
- Join a chat room
- Share a video stream ([VP8](https://en.wikipedia.org/wiki/VP8) open source video codec)
- Receive other participants' video streams
- Dynamically create chat rooms

## Screenshots

<img src="docs/images/screenshot_ipad.jpg" alt="iPad Screenshot" width="45%" style="margin-right:10px;"/> <img src="docs/images/screenshot_mobile.jpg" alt="Phone Screenshot" width="45%"/>

## System Connections

Clients each make two connections:
- A connection to the rtc-chat server via WebSocket, used for exchanging the session description protocol information, as well as communicating client intentions (e.g. "I want to join chat room X", "I want to send a video stream") and receiving relevant broadcasted messages (e.g. "user Y joined the chat room").
- A connection to a media gateway server (TURN server). All media streams are sent to gateway and then relayed to the server for processing and forwarding to other clients. The gateway is needed because connecting rtc-chat server and client devices based on IP addresses alone doesn't work reliably, since client devices often don't actually have a public IP address (see CG-NAT).
![System Connections Diagram](docs/images/system_connections.png)

## Code Architecture

The code structure mostly adheres to an event-based [Domain Driven Design (DDD)](https://martinfowler.com/bliki/DomainDrivenDesign.html) approach.
The code consists of a single application with the code structured into two separate bounded contexts in the spirit of DDD:
- Signaling bounded context:  
  Responsible for managing participants in chat rooms, keeping track of the corresponding WebSocket connections, and sending and receiving messages via WebSocket.
- Selective Forwarding Unit (SFU) bounded context:  
  Responsible for establishing WebRTC connections from the server to the clients, based on the WebRTC standards implemented by all major browsers. This includes establishing a connection using [Interactive Connectivity Establishment (ICE)](https://en.wikipedia.org/wiki/Interactive_Connectivity_Establishment), parsing/compiling session protocol description messages, and implementing [DTLS-SRTP](https://docs.oracle.com/en/industries/communications/session-border-controller/9.2.0/configuration/dtls-srtp-overview.html) handshake procedures for encryption.  
  It also parses incoming media stream (UDP) packages, rewriting their metadata and forwarding them to other clients.

There are no direct dependencies between bounded contexts. There is a "shared" package containing the event definitions used for between-context messages.
[NATS](https://nats.io/) is used as a lightweight asynchronous message broker, publishing events within and between bounded contexts.

The code of each bounded context is structured into the following layers.
- Infrastructure Implementation Layer
- Application Layer
- Infrastructure Interface Layer
- Domain Layer
Code is only allowed to depend on code in the same or a lower layer.
The following diagram shows an overview of some of the code's service classes.
![Code Architecture Diagram](docs/images/code_architecture.png)
## Deployment

To deploy this project, a running NATS instance is needed as a message broker.
The server can be run in STUN or TURN configuration.
When running with STUN (--stun.enabled=true), a media gateway is not needed, but depending on network configurations, clients might not be able to connect reliably.
When running with a TURN media gateway (recommended), a TURN server has to be deployed separately. Since the server depends on an API specification of the [STUNner](https://github.com/l7mp/stunner) project, a STUNner TURN server should be deployed. This requires a running Kubernetes cluster.

Docker can be used for deployement:
```bash
  docker build -t rtc-chat .
  docker run rtc-chat -e NATS_SERVER_URI=localhost:4222 -e TURN_SERVER_URI=localhost:1234
```
When using a Kubernetes cluster, one has to configure the same environmental variables accordingly.


## Acknowledgements
Cool projects used:
- [ICE4J - For making ICE connections](https://github.com/jitsi/ice4j)
- [Libjitsi - For de/encrypting RTP packet payloads](https://github.com/jitsi/libjitsi)
- [Bouncy Castle - For generating cryptographic certificates](https://www.bouncycastle.org/)
- [ArchUnit - For unit testing code dependencies](https://www.archunit.org/)
- [NATS - As a lightweight message broker](https://nats.io/)
- [STUNner - For setting up a TURN server in Kubernetes](https://github.com/l7mp/stunner)
## Authors

- [Matthias Weidenthaler](https://www.github.com/wematthias)
