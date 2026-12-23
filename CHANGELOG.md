# Changelog

## v0.3-concurrency
- Added a way for the server to send incoming clients into threads
- Made Partition and TopicManager thread safe
- stop() now closes all open client connections

## v0.2-networking
- Added a TCP server
- Added consumer and producer classes
- Added a protocol handler to turn incoming commands into replies

## v0.1-inmemory
- Added core functionality to project
- Added Message, Partition, Topic, TopicManager and MessageLocation classes