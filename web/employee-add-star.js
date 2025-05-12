let add_star = $("#add_star");

/**
 * Handle the data returned by LoginServlet
 * @param resultDataString jsonObject
 */
function handleStarResult(resultDataString) {
    let resultDataJson = JSON.parse(resultDataString);

    console.log("handle login response");
    console.log(resultDataJson);
    console.log(resultDataJson["status"]);

    // If login succeeds, it will redirect the user to home.html
    if (resultDataJson["status"] === "success") {
        let successMessage = "Successfully added \"" + resultDataJson["starId"] + "\" to database.";
        displayMessage(successMessage, "success");
    } else {
        // If login fails, the web page will display
        // error messages on <div> with id "login_error_message"
        console.log("show error message");
        console.log(resultDataJson["message"]);
        $("#star_error_message").text(resultDataJson["message"]);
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
function submitStarForm(formSubmitEvent) {
    console.log("submit star form");
    /**
     * When users click the submit button, the browser will not direct
     * users to the url defined in HTML form. Instead, it will call this
     * event handler when the event is triggered.
     */
    formSubmitEvent.preventDefault();

    $.ajax(
        "api/addStar", {
            method: "POST",
            data: add_star.serialize(),
            success: handleStarResult
        }
    );
}

// Bind the submit action of the form to a handler function
add_star.submit(submitStarForm);

jQuery(document).ready(function() {
    let link = jQuery('<a>', {
        text: 'AddMovieStar',
        class: 'btn btn-link',
        href: 'employee-add-star.html'
    });
    jQuery("#AddStarButton").append(link);
});

jQuery(document).ready(function() {
    let link = jQuery('<a>', {
        text: 'AddMovie',
        class: 'btn btn-link',
        href: 'employee-add-movie.html'
    });
    jQuery("#AddMovieButton").append(link);
});

jQuery(document).ready(function() {
    let link = jQuery('<a>', {
        text: 'MovieHome',
        class: 'btn btn-link',
        href: 'home.html'
    });
    jQuery("#MovieHomeButton").append(link);
});