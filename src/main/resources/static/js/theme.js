// Auto-theme configuration
var autoThemeElement = document.getElementById('auto-theme');
if (autoThemeElement) {
    // Add the value of 'auto-theme' as a class to the body
    var themeClasses = autoThemeElement.value.split(' ');

    // Add each class to the body
    themeClasses.forEach(function (className) {
        document.body.classList.add(className);
    });

    // Check if the element with id 'auto-left-top' exists
    var autoLeftTopElement = document.getElementById('auto-left-top');
    if (autoLeftTopElement) {
        // Prepend an image to the 'header' element with the source from 'auto-left-top'
        var leftImage = document.createElement('img');
        leftImage.src = autoLeftTopElement.value;
        leftImage.className = 'header-left';
        document.querySelector('header').prepend(leftImage);
    }

    // Check if the element with id 'auto-right-top' exists
    var autoRightTopElement = document.getElementById('auto-right-top');
    if (autoRightTopElement) {
        // Append an image to the 'header' element with the source from 'auto-right-top'
        var rightImage = document.createElement('img');
        rightImage.src = autoRightTopElement.value;
        rightImage.className = 'header-right';
        document.querySelector('header').append(rightImage);
    }
}
