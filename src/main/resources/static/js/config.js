var rooturl = '.thegioididong.com';

document.query = { siteId: 1 };
document.cusIdKey = "_customerId";
document.isStickyHeader = true;

$(document).ready(function () {
    if (typeof loadBannerPMHSticky === "function") {
        loadBannerPMHSticky(true, 0);
    }
});
