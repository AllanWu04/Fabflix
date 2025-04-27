
function handleGenreResult(resultData){
    let genreLinks = jQuery("#genres");
    resultData.forEach(genre=>{
        let glink = `<a href="movie-list.html?genre=${genre["id"]}" style="margin-right: 20px;">${genre["name"]}</a>`
        genreLinks.append(glink);
        }
    );
}

function handleTitleResult(resultData){
    let titleLinks = jQuery("#titles");

}