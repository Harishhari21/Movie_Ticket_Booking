(function () {
    document.querySelectorAll(".js-search-suggest").forEach(function (input) {
        var parent = input.parentElement;
        parent.style.position = "relative";

        var dropdown = document.createElement("div");
        dropdown.className = "search-suggestions-dropdown list-group shadow";
        dropdown.style.display = "none";
        parent.appendChild(dropdown);

        var timer = null;
        var requestSeq = 0;
        var activeIndex = -1;

        function hide() {
            dropdown.style.display = "none";
            dropdown.innerHTML = "";
            activeIndex = -1;
        }

        function choose(item) {
            hide();
            if (item.type === "Theatre" && item.id) {
                window.location.href = "/theatres/" + item.id;
                return;
            }
            input.value = item.label;
            if (input.form) {
                input.form.submit();
            }
        }

        function render(items) {
            dropdown.innerHTML = "";
            activeIndex = -1;
            if (!items.length) {
                hide();
                return;
            }
            items.forEach(function (item) {
                var row = document.createElement("button");
                row.type = "button";
                row.className = "list-group-item list-group-item-action d-flex justify-content-between align-items-center gap-2 py-2";

                var label = document.createElement("span");
                label.className = "text-truncate";
                label.textContent = item.label;
                row.appendChild(label);

                var tag = document.createElement("span");
                tag.className = "badge " + (item.type === "Theatre" ? "bg-danger" : "bg-secondary");
                tag.textContent = item.type;
                row.appendChild(tag);

                row.addEventListener("mousedown", function (event) {
                    event.preventDefault();
                    choose(item);
                });
                dropdown.appendChild(row);
            });
            dropdown.style.display = "block";
        }

        input.addEventListener("input", function () {
            var term = input.value.trim();
            clearTimeout(timer);
            if (term.length < 2) {
                hide();
                return;
            }
            timer = setTimeout(function () {
                var seq = ++requestSeq;
                fetch("/api/search-suggestions?keyword=" + encodeURIComponent(term))
                    .then(function (response) { return response.ok ? response.json() : []; })
                    .then(function (items) {
                        if (seq === requestSeq && input.value.trim() === term) {
                            render(items);
                        }
                    })
                    .catch(function () { hide(); });
            }, 200);
        });

        input.addEventListener("keydown", function (event) {
            var rows = dropdown.querySelectorAll(".list-group-item");
            if (!rows.length || dropdown.style.display === "none") {
                return;
            }
            if (event.key === "ArrowDown" || event.key === "ArrowUp") {
                event.preventDefault();
                activeIndex = event.key === "ArrowDown"
                    ? Math.min(activeIndex + 1, rows.length - 1)
                    : Math.max(activeIndex - 1, 0);
                rows.forEach(function (row, i) {
                    row.classList.toggle("active", i === activeIndex);
                });
            } else if (event.key === "Enter" && activeIndex >= 0) {
                event.preventDefault();
                rows[activeIndex].dispatchEvent(new Event("mousedown"));
            } else if (event.key === "Escape") {
                hide();
            }
        });

        input.addEventListener("blur", function () {
            setTimeout(hide, 150);
        });
    });
})();
