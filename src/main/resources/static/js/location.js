const CookieCustomerLocation = () => {
    let nameCookie = 'DMX_Personal';
    if (isStaging) nameCookie += '_Staging';
    if (isBeta) nameCookie += '_Beta';
    return nameCookie;
}

function initFadeRemindLocation() {
    var remindElems = document.querySelectorAll('.remind_location');
    remindElems.forEach(function (elem) {
        elem.classList.remove('hide');
    });
    const remind = document.querySelector('.remind_location');
    if (remind) {
        setTimeout(() => {
            remind.classList.add('fade-out');

            setTimeout(() => {
                remind.style.display = 'none';
            }, 2000);
        }, 10000);
    }
}

function hasLocationTwoLevel(cus) {
    return cus && cus.ProvinceId > 0 && cus.WardId > 0;
}

function inintRemindLocation() {
    var remindElems = document.querySelectorAll('.remind_location');

    if (remindElems.length === 0) return;

    var locationCookie = getCookieV2(CookieCustomerLocation());

    if (locationCookie) {
        var customer = null;
        try {
            customer = JSON.parse(locationCookie);
        } catch (e) {
            console.warn("Cookie location không hợp lệ:", locationCookie, e);
        }

        if (!hasLocationTwoLevel(customer)) {
            if (getCookieV2("offRemindLocation") !== "1") {
                initFadeRemindLocation();
            }
        } else {
            return;
        }
    }
    if (getCookieV2(GetNamCookiesRunlive(cookieHis)) === '') {
        if (getCookieV2("offRemindLocation") !== "1") {
            initFadeRemindLocation();
        }
        return;
    } else {
        $.ajax({
            url: `${lsmhPath}`,
            type: 'GET',
            success: function (res) {
                // Có cookie nhưng hết hạn hoặc không hợp lệ => chưa đăng nhập
                if (res.statusCode === 400) {
                    if (getCookieV2("offRemindLocation") !== "1") {
                        initFadeRemindLocation();
                    }
                }
            },
            error: function (xhr) {
                console.error(xhr);
            }
        });
        return;
    }
}

// Event listeners
document.addEventListener('DOMContentLoaded', function () {
    const remindLocation = document.querySelector('.remind_location');
    if (remindLocation) {
        remindLocation.addEventListener('click', (e) => {
            e.stopPropagation();
        });
    }

    const remindChange = document.querySelector('.remind_change');
    if (remindChange) {
        remindChange.addEventListener('click', (e) => {
            e.stopPropagation();
            OpenLocation();
        });
    }

    const remindBtnClose = document.querySelector('.remind_btn-close');
    if (remindBtnClose) {
        remindBtnClose.addEventListener('click', (e) => {
            e.stopPropagation();
            $('.remind_location').addClass('hide');
            setCookie("offRemindLocation", 1, 30);
        });
    }
});
