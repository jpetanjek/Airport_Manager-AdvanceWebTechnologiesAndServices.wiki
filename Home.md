There is an airport and aircraft management system. Initially the system has none attached airport. An individual airport can be added to the system by sending a request. The selected airport can to be deleted from the system. Each airport is identified by its unique identifier (icao), and contains name information, country (iso_contry), geo location based on name.

Operations The SOAP of the AerodromiWS web service from the NWTiS_2020 application can only be called by the application {username} _application_1. These are the following activities:

register your group leading to creating and running a thread to send MQTT messages to planes of active airports from his group. The group is initially blocked so the tree waits activation. The user can have only one active registration. The next request will be stopped on the monitor until the previous registration is completed (after all messages have been sent or the user requests deregistration)
log out (deregister) your group which leads to interruption and deletion of the thread for sending MQTT messages.
activate your group leading to the execution of a thread that sends MQTT messages to airports
block your group leading to putting the tree in standby mode
get the status of your group
add, delete, activate, block an airport from your group (one, more or all)
Get airports from your group
obtain the status of the selected airport from your group
Commands can be seen in NWTiS_2019_2020_v1.0.pdf