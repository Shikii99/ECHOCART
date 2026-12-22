const API_BASE_URL = "http://localhost:8080";

async function checkProductServer() {
  const status = document.getElementById("apiStatus");
  try {
    const response = await fetch(`${API_BASE_URL}/electronics`);
    if (!response.ok) throw new Error(`Server returned ${response.status}`);
    const products = await response.json();
    status.textContent = `Backend connected successfully. Electronics products found: ${products.length}.`;
  } catch (error) {
    status.textContent = "Could not connect to the backend. Start the Java server and check your MySQL connection.";
    console.error("EchoCart API connection:", error);
  }
}

document.getElementById("searchForm").addEventListener("submit", (event) => {
  event.preventDefault();
  const searchTerm = document.getElementById("searchInput").value.trim();
  if (!searchTerm) return;
  // Search-page functionality can be connected when the product listing page is added.
  alert(`Search entered: ${searchTerm}`);
});

checkProductServer();
