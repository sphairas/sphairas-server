// Sidebar toggle — persists state in localStorage
function toggleSidebar() {
    var container = document.querySelector('.app-container');
    var collapsed = container.classList.toggle('sidebar-collapsed');
    localStorage.setItem('sidebarCollapsed', collapsed ? '1' : '0');
}

// Restore sidebar state on page load
document.addEventListener('DOMContentLoaded', function () {
    if (localStorage.getItem('sidebarCollapsed') === '1') {
        var container = document.querySelector('.app-container');
        if (container) container.classList.add('sidebar-collapsed');
    }
});