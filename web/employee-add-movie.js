let add_movie = $("#add_movie");

/**
 * Handle the data returned by LoginServlet
 * @param resultDataString jsonObject
 */
function handleMovieResult(resultDataString) {
    let resultDataJson = JSON.parse(resultDataString);

    console.log("handle movie response");
    console.log(resultDataJson);
    console.log(resultDataJson["status"]);

    if (resultDataJson["status"] === "success" && !(resultDataJson["info"].includes("ERROR"))) {
        displayMessage(resultDataJson["info"], "success");
    } else {
        // If login fails, the web page will display
        // error messages on <div> with id "login_error_message"
        console.log("show error message");
        console.log(resultDataJson["info"]);
        displayMessage(resultDataJson["info"], "failure")
    }
}

function displayMessage(message, type) {
    let messageContainer = $("#messageContainer");

    messageContainer.text(message);

    if (type === "success") {
        messageContainer.css("color", "green");
    } else {
        messageContainer.css("color", "red");
    }

    messageContainer.fadeIn(500).delay(3000).fadeOut(500);
}

/**
 * Submit the form content with POST method
 * @param formSubmitEvent
 */
function submitMovieForm(formSubmitEvent) {
    console.log("submit movie form");
    /**
     * When users click the submit button, the browser will not direct
     * users to the url defined in HTML form. Instead, it will call this
     * event handler when the event is triggered.
     */
    formSubmitEvent.preventDefault();

    $.ajax(
        "api/addMovie", {
            method: "POST",
            data: add_movie.serialize(),
            success: handleMovieResult
        }
    );
}

// Bind the submit action of the form to a handler function
add_movie.submit(submitMovieForm);