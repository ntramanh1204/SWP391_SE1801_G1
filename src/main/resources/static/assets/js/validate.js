function profileSubmit(formId) {
    preventSubmit(formId);
    let form = document.getElementById(formId);
    let phone = document.getElementById("phone-input").value;

    if (phone !== "") {
        if (isValidPhoneNumber) {
            alert("Số điện thoại không hợp lệ!");
            return;
        }
    }

    form.submit();
}
function changePasswordSubmit(formId) {
    preventSubmit(formId);

    let password = document.getElementById("newPass-input").value;
    let repassword = document.getElementById("confirmPass-input").value;
    let form = document.getElementById(formId);

    if (password !== repassword) {
        alert("Mật khẩu không khớp!");
        return;
    }

    form.submit();
}

function registerSubmit(formId) {
    preventSubmit(formId);

    let email = document.getElementById("email-input").value;
    let password = document.getElementById("password-input").value;
    let repassword = document.getElementById("repassword-input").value;
    let phone = document.getElementById("phone-input").value;
    let form = document.getElementById(formId);
    let username = document.getElementById("username").value;
    let firstname= document.getElementById("firstname").value;
    let lastname= document.getElementById("lastname").value;
    //check username contains space
    if (username.includes(" ")) {
        alert("Tên đăng nhập không được chứa khoảng trắng!");
        return;
    }
    if (username.length < 6) {
        alert("Tên đăng nhập phải có ít nhất 6 ký tự!");
        return;
    }
    if (username.length > 20) {
        alert("Tên đăng nhập không được quá 20 ký tự!");
        return;
    }
    if (firstname.includes(" ")) {
        alert("Tên không được chứa khoảng trắng!");
        return;
    }
    if(lastname.includes(" ")) {
        alert("Họ không được chứa khoảng trắng!");
        return;
    }
    if(email.includes(" ")) {
        alert("Email không được chứa khoảng trắng!");
        return;
    }
    if (!isValidEmail(email)) {
        alert("Email " + email + " không hợp lệ!");
        return;
    }

    if (phone !== "") {
        if (phone.length != 10) {
            alert("Số điện thoại phải có 10 chữ số!");
            return;
        }
        if (!isValidPhoneNumber) {
            alert("Số điện thoại không hợp lệ!");
            return;
        }
    }
    //check password contains space
    if (password.includes(" ")) {
        alert("Mật khẩu không được chứa khoảng trắng!");
        return;
    }
    if (password.length < 8) {
        alert("Mật khẩu phải có ít nhất 8 ký tự!");
        return;
    }

    if (password !== repassword) {
        alert("Mật khẩu không khớp!");
        return;
    }
    form.submit();
}

function isValidEmail(email) {
    let emailRegex = /^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,6}$/;
    return emailRegex.test(email);
}

function isValidPhoneNumber(phoneNumber) {
    // Regular expression to match exactly 10 digits
    let phoneRegex = /^[0-9]+$/;

    // Test the phone number against the regex
    return phoneRegex.test(phoneNumber);
}

function preventSubmit(id) {
    document.getElementById(id).addEventListener('submit', function (event) {
        // Prevent form submission
        event.preventDefault();
    });
}
