// MAIN JS FILE 
$(document).ready(function () {
  // jQuery STARTS----------------------------------------------------------------------------------------------------------------
    

// FETCH APPDATA 
var appData = {
    "appName" : "TrackMint",
    "version" : "1.0.3 (Stable)",
    "author" : "Md. Muhibbur Rahman",
    "email" : "muhib2929@gmail",
    "github" : "https://github.com/muhib68442",
    "portfolio" : "https://muhib68442.github.io/Portfolio",
    "appPage" : "trackmint.netlify.app",
    "whatsNew" : [
        "Shareable List",
        "Mini Calculatopr",
        "App Lock",
        "Backup & Restore",
        "Enhanced UI"
    ]
};

// DOM MANIPULATION
$(".appName").text(appData.appName);
$(".appVer").text(appData.version);
$(".appPage").attr("href", appData.appPage);
$(".developer").attr("href", appData.portfolio);
$(".report").attr("href", "mailto:"+appData.email);

// SHOW WHATS NEW 
for (let i = 0; i < appData.whatsNew.length; i++) {
    $(".whatsNewUl").append(`
        <li>${appData.whatsNew[i]}</li>
    `)
}




// INITIAL SETTINGS
function initialSettings(){
    if (!localStorage.getItem("settings")) {
        let settings = [{
            currency: "BDT",
            theme: "light",
            fontSize: "medium",
            isFirstTime : "true",
            appLock: "0000" 
        }];
        localStorage.setItem("settings", JSON.stringify(settings));
        console.log("Settings saved!");
    } else {
        console.log("Settings already exist.");
    }
}
initialSettings();

let settings = JSON.parse(localStorage.getItem("settings"));


// CURRENCY ----------------------
let currencySymbol = {
    "BDT" : "৳",
    "USD" : "$",
    "EUR" : "€",
    "INR" : "₹",
    "GBP" : "£",
    "JPY" : "¥",
    "Others" : ""
}
let currencyData = JSON.parse(localStorage.getItem("settings"));
let currencyOption = currencyData[0].currency; 
// APPLY CURRENCY (CSS)
if (currencyOption === "BDT") {
    document.documentElement.style.setProperty("--currency", "৳");
} else if (currencyOption === "USD") {
    document.documentElement.style.setProperty("--currency", "$");
} else if (currencyOption === "EUR") {
    document.documentElement.style.setProperty("--currency", "€");
} else if (currencyOption === "INR") {
    document.documentElement.style.setProperty("--currency", "₹");
} else if (currencyOption === "GBP") {
    document.documentElement.style.setProperty("--currency", "£");
} else if (currencyOption === "JPY") {
    document.documentElement.style.setProperty("--currency", "¥");
}
// CHANGE THE VALUE
$("select[name='currency']").on("change", function() {
    let currency = $(this).val();
    currencyData[0].currency = currency;
    localStorage.setItem("settings", JSON.stringify(currencyData));
    window.location.href = "index.html";
});
// SHOW THE SELECTED VALUE
$("select[name='currency']").val(currencyData[0].currency);
$(".currency").text(currencySymbol[currencyData[0].currency]);
$(".record-amount").each(function() {
    let currentText = $(this).text();  
    let symbol = currencySymbol[currencyData[0].currency];
    $(this).text(currentText+" "+symbol); 
});



// SHOW EXISTING RECORDS
function showExistingRecords(){
    $("#recordList").empty();
    for (let i = 0; i < localStorage.length; i++) {
        
        let key = localStorage.key(i);
        let parsed = JSON.parse(localStorage.getItem(key));
        if(key == "settings") continue;
        // COUNT TOTAL DEPOSIT
        let totalDeposit = 0;
        for (let j = 0; j < parsed.entries.length; j++) {
            if (parsed.entries[j].sign == "+") {
                totalDeposit += parseInt(parsed.entries[j].amount);
            }
        }

        // SHOW ALL EXISTING RECORDS 
        $("#recordList").append(`
            <li id="record" class="record">
                <a> 
                    <p class="record-name">${key}</p>
                    <p class="record-amount">= ${totalDeposit} ${currencySymbol[settings[0].currency]}</p>
                    <p class="price">></p>
                </a>
            </li>
        `);
    }
}
showExistingRecords();



// ADD A RECORD
$("#addRecord").click(function () {
    let recordName = $("#recordName").val();

    if (recordName != "") {
        let obj = {
            title: recordName,
            entries: [],
        };
        localStorage.setItem(recordName, JSON.stringify(obj));
    }else{
        alert("Please enter a record name!");
        return;
    }

    let key = recordName;
    let parsed = JSON.parse(localStorage.getItem(key));

    let totalDeposit = 0;

    // CREATE HTML FOR NEW RECORD
    let addhtml = $(`
        <li style="display:none" class="record">
            <a>
                <p class="record-name">${key}</p>
                <p class="record-amount">= ${totalDeposit}</p>
                <p class="price">></p>
            </a>
        </li>
    `);

    // APPEND AND SLIDE DOWN
    $("#recordList").append(addhtml);
    addhtml.slideDown(200);
    addhtml.find("a").css("background-color", "var(--success)");
    
    // Click to the new record

    // CLEAR INPUT
    $("#recordName").val("");

    // INCREASE RECORD COUNT 
    $("#recordCount").text(parseInt($("#recordCount").text()) + 1);

});

// COUNT TOTAL RECORDS & TOTAL EXPENSE
function countRecordExpense(){
    let totalRecords = 0;
    let totalExpense = 0;
    for (let i = 0; i < localStorage.length; i++) {
        let key = localStorage.key(i);
        let parsed = JSON.parse(localStorage.getItem(key));
        totalRecords++;
        for (let j = 0; j < parsed.entries.length; j++) {
            if (parsed.entries[j].sign == "-") {
                totalExpense += parseInt(parsed.entries[j].amount);
            }
        }
    }
    $("#recordCount").text(totalRecords-1);
    $("#expenseCount").text(totalExpense);
}
countRecordExpense();



var title = '';
$(document).on("click", ".record", function(){

    title = $(this).find("p:first").text();

    $("#index").hide(200);
    $("#expenses").show(200);

    // EXPENSES.HTML PAGE----------------------------------------------

    var getTitle = title;

    // SHOW EXPENSES 
    $(".expenses-container").empty();
    $("#totalDeposit").empty(); // empty before showing
    $("#totalExpense").empty();
    
    for (let i = 0; i < localStorage.length; i++) {
        let key = localStorage.key(i);
        let parsed = JSON.parse(localStorage.getItem(key));
        

        // CHANGE BAR TITLE
        $("#recordTitle").val(getTitle);

        if (key == getTitle) {
            for(let j = 0; j < parsed.entries.length; j++){

                // SHOW ENTRIES
                $(".expenses-container").append(`
                    <div class="entry">
                        <input type="text" id="recordName" value="${parsed.entries[j].name}" readonly>
                        <input type="text" style="${(parsed.entries[j].sign)=="-"?"color:var(--danger);":"color:var(--success);"}" name="record_sign" id="recordSign" value="${parsed.entries[j].sign}" readonly>
                        <input type="text" style="${(parsed.entries[j].sign)=="-"?"color:var(--danger);":"color:var(--success);"}" name="record_value" id="recordValue" value="${parsed.entries[j].amount}" readonly>
                    </div>
                `);

                // DETERMINE DEPOSIT AND EXPENSE 
                function determineDepositExpense() {
                    let deposit = 0;
                    let expense = 0;
                    $("#totalDeposit").empty();
                    $("#totalExpense").empty();

                    for (let k = 0; k < parsed.entries.length; k++) {
                        let amount = parseFloat(parsed.entries[k].amount) || 0; // parse as float
                        if (parsed.entries[k].sign == "+") {
                            deposit += amount;
                        } else {
                            expense += amount;
                        }
                    }
                    // UI update with integer/float formatting
                    $("#totalDeposit").text(formatNumber(deposit));
                    $("#totalExpense").text(formatNumber(expense));
                }
                determineDepositExpense();
            }
        }
    }// show expenses ends


    // DELETE A RECORD 
    $("#deleteRecord").click(() => {
        let sure = confirm(`Are you sure want to delete Record : ${getTitle}`);
        if (sure) {
            localStorage.removeItem(getTitle);
            // window.location.href = "index.html";
        }
        $("#backbtn").click();
    })


    // EDIT A RECORD NAME
    function renameLocalStorageKey(oldKey, newKey) {
        let value = localStorage.getItem(oldKey);
        if (value) {
            localStorage.setItem(newKey, value);
            localStorage.removeItem(oldKey);
        }
    }
    let oldTitle = $("#recordTitle").val();
    $("#recordTitle").dblclick(function () {
        $(this).removeAttr("readonly").focus();

        $(this).one("blur", function () {
            $(this).attr("readonly", true);

            let newTitle = $(this).val().trim();

            if (newTitle && newTitle !== oldTitle) {
                renameLocalStorageKey(oldTitle, newTitle);
                oldTitle = newTitle;
                console.log("Key renamed:", oldTitle, "→", newTitle);
            }
        });
    });
  

    // ADD ENTRY IF PLUS [+]
    $("#plus").click(() => {
        if($("#entryName").val() == "" || $("#entryAmount").val() == "") return;

        let entryName = $("#entryName").val();
        let entryAmount = $("#entryAmount").val();
        let sign = "+";

        let tourKey = $("#recordTitle").val();
        let parsed = JSON.parse(localStorage.getItem(tourKey));

        let obj = {
            name: entryName,
            sign: sign,
            amount: entryAmount,
        };

        // localStorage update
        parsed.entries.push(obj);
        localStorage.setItem(tourKey, JSON.stringify(parsed));

        // SCROLL DOWN 
        $(".expenses-container").scrollTop($(".expenses-container")[0].scrollHeight);

        // ADD NEW ENTRY [+] (SMOOTH APPEND)
        let color = sign === "+" ? "var(--success)" : "var(--danger)";
        let $newRecord = $(`
            <div class="entry" style="display:none">
                <input type="text" id="recordName" value="${entryName}" readonly>
                <input type="text" id="recordSign" value="${sign}" readonly>
                <input type="text" id="recordValue" value="${entryAmount}" style="color:${color}" readonly>
            </div>
        `);

        $(".expenses-container").append($newRecord);
        $newRecord.slideDown(200); 

        // UPDATE TOTAL DEPOSIT 
        $("#totalDeposit").text(parseInt($("#totalDeposit").text()) + parseInt(entryAmount));

        // input clear
        $("#entryName").val("");
        $("#entryAmount").val("");
    });


    // ADD ENTRY IF MINUS [-]
    $("#minus").click(() => {
        if($("#entryName").val() == "" || $("#entryAmount").val() == "") return;
        let entryName = $("#entryName").val();
        let entryAmount = $("#entryAmount").val();
        let sign = "-";

        let tourKey = $("#recordTitle").val();
        let parsed = JSON.parse(localStorage.getItem(tourKey));
        let obj = {
            name: entryName,
            sign: sign,
            amount: entryAmount,
        };
        parsed.entries.push(obj);
        localStorage.setItem(tourKey, JSON.stringify(parsed));
        
        // SCROLL DOWN 
        $(".expenses-container").scrollTop($(".expenses-container")[0].scrollHeight);

        // ADD NEW ENTRY [-] (SMOOTH APPEND)
        let color = sign === "+" ? "var(--success)" : "var(--danger)";
        let $newRecord = $(`
            <div class="entry" style="display:none">
                <input type="text" id="recordName" value="${entryName}" readonly>
                <input type="text" id="recordSign" value="${sign}" style="color:${color}" readonly>
                <input type="text" id="recordValue" value="${entryAmount}" style="color:${color}" readonly>
            </div>
        `);

        $(".expenses-container").append($newRecord);
        $newRecord.slideDown(200); 


        // UPDATE TOTAL EXPENSE
        $("#totalExpense").text(parseInt($("#totalExpense").text()) + parseInt(entryAmount));


        // input clear
        $("#entryName").val("");
        $("#entryAmount").val("");

    })


    // TOTAL [=]
    $("#equal").click(() => {
        var total = 0;

        $(".expenses-container .total-hr, .expenses-container .entry#totalRecord").remove();

        for (let i = 0; i < localStorage.length; i++) {
            let key = localStorage.key(i);
            let parsed = JSON.parse(localStorage.getItem(key));
            if(key != getTitle) continue;

            for (let j = 0; j < parsed.entries.length; j++) {
                let amount = parseFloat(parsed.entries[j].amount) || 0;
                if (parsed.entries[j].sign == "+") total += amount;
                else total -= amount;
            }
        }

        let sign = total < 0 ? "-" : "+";
        let style = "font-family: fontSB; font-size: 1.1rem;";
        let color = total < 0 ? "var(--danger)" : "var(--success)";
        let value = Math.abs(total) % 1 === 0 ? Math.abs(total) : Math.abs(total).toFixed(2);

        let totalHtml = `
            <hr class="total-hr" style="display:none; border-color:${color};">
            <div class="entry" id="totalRecord" style="display:none">
                <input type="text" id="recordName" value="Remaining" readonly style="${style}">
                <input type="text" id="recordSign" value="${sign}" readonly style="color:${color}; ${style}">
                <input type="text" id="recordValue" value="${value}" readonly style="color:${color}; ${style}">
            </div>
        `;

        $(".expenses-container").append(totalHtml);

        $(".total-hr").fadeIn(200);
        $("#totalRecord").slideDown(200);
    });



    // EDIT A ENTRY 
    $("#recordName").dblclick(function() {
        var oldData = $(this).val();

        $(this).removeAttr("readonly").focus(); 

        $(this).one("blur", function() {
            $(this).attr("readonly", true); 

            let newTitle = $(this).val(); 
            let oldTitle = oldData;

            // console.log("Key renamed:", oldTitle, "→", newTitle);

            

        });
    });


    // BACK()
    $("#backbtn").click(function(){
        $("#expenses").hide(200); 
        $("#index").show(200);    
        showExistingRecords();
        countRecordExpense();

    });


})  // Record On-Click ENDS HERE ! ---------------




// SETTINGS, ABOUT - SPA 
$("#settingsBtn").click(function(){
    $("#index").slideUp(200);    
    $("#settings").slideDown(200);   
});

$("#backbtnSettings").click(function(){
    $("#settings").slideUp(200);     
    $("#index").slideDown(200);   
});

$("#aboutBtn").click(function(){
    $("#index").slideUp(200);     
    $("#about").slideDown(200);  
});

$("#backbtnAbout").click(function(){
    $("#about").slideUp(200);     
    $("#index").slideDown(200);   
});


function formatNumber(num) {
    return Number.isInteger(num) ? num : num.toFixed(2);
}


// DETERMINE DEPOSIT AND EXPENSE
function formatNumber(num) {
    // integer হলে 그대로, floating point হলে 2 decimal
    return num % 1 === 0 ? num : num.toFixed(2);
}
function determineDepositExpense() {
    let tourKey = $("#recordTitle").val();
    let parsed = JSON.parse(localStorage.getItem(tourKey));

    let deposit = 0.00;
    let expense = 0.00;

    parsed.entries.forEach(entry => {
        let sign = entry.sign.trim();
        let amount = parseFloat(entry.amount) || 0;
        console.log(amount);

        if (sign === "+") deposit += amount;
        else if (sign === "-") expense += amount;
    });

    // UI update
    $("#totalDeposit").text(formatNumber(deposit));
    $("#totalExpense").text(formatNumber(expense));
}



// UPDATE ENTRY COLORS BASED ON SIGN
function updateEntryColors() {
    $(".entry").each(function() {
        let signInput = $(this).find("#recordSign");
        let valueInput = $(this).find("#recordValue");

        let sign = signInput.val().trim();

        if(sign === "-") {
            signInput.css("color", "var(--danger)");
            valueInput.css("color", "var(--danger)");
        } else {
            signInput.css("color", "var(--success)");
            valueInput.css("color", "var(--success)");
        }
    });
}

// EDIT A ENTRY 
$(document).on("dblclick", ".entry input", function(){
    let $input = $(this);
    let oldValue = $input.val();

    $input.removeAttr("readonly").focus();

    $input.one("blur", function() {
        $input.attr("readonly", true); 
        let newValue = $input.val();

        if(newValue !== oldValue){
            // Get current record key (title)
            let tourKey = $("#recordTitle").val();
            let parsed = JSON.parse(localStorage.getItem(tourKey));

            // Find index of this entry
            let index = $input.closest(".entry").index(); 

            // Detect which field is being edited
            if($input.is("#recordName")){
                parsed.entries[index].name = newValue;
            }
            else if($input.is("#recordSign")){
                parsed.entries[index].sign = newValue;
            }
            else if($input.is("#recordValue")){
                parsed.entries[index].amount = newValue;
            }


            // Save back to localStorage
            localStorage.setItem(tourKey, JSON.stringify(parsed));
            // determineDepositExpense();

            console.log("Updated:", oldValue, "→", newValue);

            determineDepositExpense();
            updateEntryColors();

        }
    });
});


// QUICK CALCULATOR 
$("#calculatorBtn").click(function(){
    $(".quick-calc").toggle(200).css("display", "flex");

    if($(".quick-calc").is(":visible")){
        $("#calcInput").focus();
    }
})
$("#calcOutput").click(function(){
    $("#entryAmount").val(  $("#calcOutput").text().replace("= ", "")  );
    $("#entryName").focus();
})
$(".quick-calc").keyup(function() {
    let currentValue = $("#calcInput").val().trim();

    if (currentValue === "") {
        $("#calcOutput").text("= 0.00");
        return;
    }

    try {
        // Only allow numbers, +, -, *, /, ., parentheses
        if (/^[0-9+\-*/().\s]+$/.test(currentValue)) {
            let sum = Function(`return ${currentValue}`)(); 
            sum = Math.round(sum * 100) / 100; // 2 decimal fix
            $("#calcOutput").text(`= ${sum}`);
        } else {
            $("#calcOutput").text("= NaN");
        }
    } catch {
        $("#calcOutput").text("= NaN");
    }
});



// COPY FEATURE 
$("#copyBtn").click(function() {
    let textToCopy = "";
    let totalDeposit = 0;
    let totalExpense = 0;

        // LOOP THE ENTRIES
        $(".expenses-container .entry").each(function() {
            let name   = $(this).find('input[id="recordName"]').val() || "Unknown";
            let sign   = $(this).find('input[name="record_sign"]').val() || "+";
            let amount = parseFloat($(this).find('input[name="record_value"]').val()) || 0;

            let formattedName = name.padEnd(20, " ");
            textToCopy += `${formattedName}${sign} ${amount}\n`;

            if(sign === "+") {
                totalDeposit += amount;
            } else {
                totalExpense += amount;
            }
            console.log(name, sign, amount);
        });

    // CALCULATE REMAINING
    let remaining = (totalDeposit - totalExpense).toFixed(2);
    let totalDepositFixed = totalDeposit.toFixed(2);
    let totalExpenseFixed = totalExpense.toFixed(2);

    // SUMMARY
    textToCopy += "-".repeat(25) + "\n";
    textToCopy += "Remaining".padEnd(20, " ") + "= " + remaining +" "+ currencySymbol[settings[0].currency]+" \n";
    textToCopy += "Total Deposit".padEnd(20, " ") + "= " + totalDepositFixed +" "+ currencySymbol[settings[0].currency]+ "\n";
    textToCopy += "Total Expense".padEnd(20, " ") + "= " + totalExpenseFixed +" "+ currencySymbol[settings[0].currency]+ "\n";

    // COPY TO CLIPBOARD
    navigator.clipboard.writeText(textToCopy)
        .then(() => {
            alert("Copied to clipboard ✅");
        })
        .catch(err => {
            console.error("Copy failed:", err);
        });
});



// THEME 

// CHANGE CSS 
if(settings[0].theme === "dark") {
    document.documentElement.classList.add("dark");
} else {
    document.documentElement.classList.remove("dark");
}
// CHANGE THE VALUE 
$("input[name='theme']").on("change", function() {
    let theme = $(this).val();
    let themeData = JSON.parse(localStorage.getItem("settings"));
    themeData[0].theme = theme;
    localStorage.setItem("settings", JSON.stringify(themeData));
    window.location.href = "index.html";
})
// SHOW THE SELECTED VALUE 
$("input[name='theme']").each(function() {
    let theme = $(this).val();
    if(theme === settings[0].theme) {
        $(this).prop("checked", true);
    }
})




// SHARE APP
$(".shareApp").click(function(){

    let shareText = `✨ ${appData.appName} – Your Expense, Your Control!
🚀 Try it now: ${appData.appPage}  
📊 Track, Manage & Save smarter!`;
    navigator.clipboard.writeText(shareText)
        .then(() => {
            alert("Link copied to clipboard. Share it with your friends !");
        })
        .catch(err => {
            console.error("Copy failed:", err);
        });
})

// ABOUT APP 
$(".aboutApp").click(function(){
    $("#settings").slideUp(200);     
    $("#about").slideDown(200);
})

// BACKUP
$("#backupBtn").click(function() {
    let data = {};

    // COLLECT LOCALSTORAGE DATA 
    for (let i = 0; i < localStorage.length; i++) {
        let key = localStorage.key(i);
        data[key] = localStorage.getItem(key);
    }

    let jsonData = JSON.stringify(data, null, 4);

    // CREATE DOWNLOAD LINK
    let blob = new Blob([jsonData], { type: "application/json" });
    let url = URL.createObjectURL(blob);
    let a = document.createElement("a");
    a.href = url;
    a.download = "trackmint_backup_" + new Date().toLocaleString("en-GB").replace(/[/,]/g, "-").replace(/ /g, "_").replace(/:/g, "-") + ".json";
    // trackmint_backup_27-08-2025-_20-51-54.json
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);

    setTimeout(() => {
        alert("Backup Downloaded successfully!");
    }, 3000);
});


// RESTORE ------------------------
$("#restoreSlide").on("click", function() {
    $("#restoreFile").slideToggle(200);
});

$("#restoreFile").on("change", function () {
    if (this.files.length > 0) {
        $("#restoreBtn").fadeIn(200);
    } else {
        $("#restoreBtn").fadeOut(200);
    }
});

$("#restoreBtn").on("click", function () {
    let file = $("#restoreFile")[0].files[0];
    if (!file) return alert("Select a backup file first!");

    let reader = new FileReader();
    reader.onload = e => {
        try {
            let data = JSON.parse(e.target.result);
            // localStorage.clear();
            $.each(data, (k, v) => localStorage.setItem(k, v));
            alert("Restore successful!");
            window.location.href = "index.html";
        } catch {
            alert("Invalid file!");
        }
    };
    reader.readAsText(file);
});


// REFRESH APP 
$("#refreshApp").click(function(){
    window.location.href = "index.html";
})


// FONT SIZE ----------
let fontSizeOption = settings[0].fontSize; 
// APPLY FONT SIZE (CSS)
if (fontSizeOption === "medium") {
    document.documentElement.style.setProperty("--fontSize", "1rem");
} else if (fontSizeOption === "large") {
    document.documentElement.style.setProperty("--fontSize", "1.2rem");
}
// CHANGE THE VALUE
$("input[name='fsize']").on("change", function() {
    let size = $(this).attr("id");
    settings[0].fontSize = size;
    localStorage.setItem("settings", JSON.stringify(settings));
    window.location.href = "index.html";
});
// SHOW THE SELECTED VALUE
$("input[name='fsize']").each(function() {
    let size = $(this).attr("id");
    if (size === settings[0].fontSize) {
        $(this).prop("checked", true);
    }
});



// CLEAR ALL DATA 
$("#clearAllData").click(function(){
    let sure = confirm("Are you sure want to clear all data ?");
    if(!sure) return;
    localStorage.clear();
    window.location.href = "index.html";
})








// TUTORIAL & BUTTONS-----------------------------
// SHOW TUTORIAL
$("#tutorialBtn").click(function(){
    $("#settings").slideUp(200);
    $("#tutorial").slideDown(200);
});

// CLOSE TUTORIAL
$("#backbtnTutorial").click(function(){
    $("#tutorial").slideUp(200);
    $("#index").slideDown(200);
});

// SETUP APP 
$("#setupApp").click(function(){
    $("#tutorial").slideUp(200);
    $("#settings").slideDown(200);
})

// SETUP BTN (INSIDE GET STARTED)
$("#setupApp2").click(function(){
    $(".tpage").slideUp(200);
    $("#settings").slideDown(200);
})

// GET STARTED
$("#howToUse").click(function(){
    $("#tutorial").slideUp(200);
    $(".tpage").slideDown(200);
})

// GO TO DASHBOARD
$("#goToDashboard").click(function(){
    $("#tutorial").slideUp(200);
    $("#index").slideDown(200);
})

// BACKBTNTPAGE
$("#backBtnTpage").click(function(){
    $(".tpage").slideUp(200);
    $("#index").slideDown(200);
})

// OPEN TUTORIAL IF FIRST TIME / RESET
if(settings[0].isFirstTime === "true"){
    $("#index").slideUp(200);
    $("#tutorial").slideDown(200);

    settings[0].isFirstTime = "false";
    localStorage.setItem("settings", JSON.stringify(settings));
}







// jQuery ENDS--------------------------------------------
})