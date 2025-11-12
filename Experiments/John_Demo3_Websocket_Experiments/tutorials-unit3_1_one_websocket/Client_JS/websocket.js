var ws;

function connect() {
    var username = document.getElementById("username").value;
    var wsserver = "ws://localhost:8080/chat/" + username;  // Local server URL

    ws = new WebSocket(wsserver);  // Connect to local Spring Boot server

    ws.onmessage = function(event) {  
        console.log(event.data);
        var log = document.getElementById("log");
        log.innerHTML += "Message from server: " + event.data + "\n";
    };

    ws.onopen = function(event) { 
        var log = document.getElementById("log");
        log.innerHTML += "Connected to " + event.currentTarget.url + "\n";
    };

    ws.onerror = function(event) {
        console.error("WebSocket error: ", event);
        var log = document.getElementById("log");
        log.innerHTML += "Error connecting to server\n";
    };

    ws.onclose = function(event) {
        console.log("Connection closed: ", event);
        var log = document.getElementById("log");
        log.innerHTML += "Disconnected from server\n";
    };
}


function send() {  // this is how to send messages
    var content = document.getElementById("msg").value;
    ws.send(content);
}
