
function handleGenreResult(resultData){
    let genreLinks = jQuery("#genres");
    resultData.forEach(genre=>{
        let glink = `<a href="movie-list.html?genre=${genre["id"]}" style="margin-right: 20px;">${genre["name"]}</a>`
        genreLinks.append(glink);
        }
    );
}

function createTitleResult(){
    let titleLinks = jQuery("#titles");
    let chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789*"
    for (let i = 0; i < chars.length; i++){
        let char = chars[i];
        let link = `<a href="movie-list.html?prefix=${char}" style="margin-right: 10px;"> ${char}</a>`;
        titleLinks.append(link);
    }
}

jQuery("#search-form").submit(function(event) {
    event.preventDefault();
    let title = jQuery("#search-title").val();
    let year = jQuery("#search-year").val();
    let director = jQuery("#search-director").val();
    let star = jQuery("#search-star").val();
    let url = `movie-list.html?title=${encodeURIComponent(title)}&year=${encodeURIComponent(year)}
                      &director=${encodeURIComponent(director)}&star=${encodeURIComponent(star)}`;
    window.location.href = url;
});

jQuery.ajax({
    dataType: "json",
    method: "GET",
    url: "api/genres",
    success: handleGenreResult
});

createTitleResult();