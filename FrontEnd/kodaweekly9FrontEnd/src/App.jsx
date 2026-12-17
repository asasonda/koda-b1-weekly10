import { useEffect, useState } from "react";
import { getCategory, getTicket } from "./api/ticketApi";

function App() {
  const [tickets, setTickets] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function loadTickets() {
      try {
        let allTickets = [];
        let afterId = 0;
        const size = 10;
        while (true) {
          const page = await getTicket(afterId, size);
          allTickets = [...allTickets, ...page.items];
          if (!page.nextCursor) break;
          afterId = page.nextCursor;
        }

        const categoryData = await getCategory();

        setTickets(allTickets);
        setCategories(categoryData);
      } catch (error) {
        setError(error.message);
      } finally {
        setLoading(false);
      }
    }

    loadTickets();
  }, []);

  if (loading) {
    return (
      <div className="flex min-h-screen items-center justify-center">
        <p className="text-gray-500">Loading tickets...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="m-6 rounded-lg border border-red-200 bg-red-50 p-4 text-red-600">
        {error}
      </div>
    );
  }

  return (
    <main className="min-h-screen bg-gray-50 px-4 py-8 sm:px-6 lg:px-8">
      <div className="mx-auto max-w-7xl space-y-10">
        <section>
          <div className="mb-6 flex flex-wrap items-center justify-between gap-4">
            <div>
              <h1 className="text-2xl font-bold text-gray-900 sm:text-3xl">
                Ticket
              </h1>
            </div>
          </div>

          <div className="overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full min-w-[1050px] text-left text-sm">
                <thead className="border-b border-gray-200 text-xs uppercase tracking-wider text-gray-600">
                  <tr>
                    <th className="px-5 py-4">ID</th>
                    <th className="px-5 py-4">Report Number</th>
                    <th className="px-5 py-4">Title</th>
                    <th className="px-5 py-4">Description</th>
                    <th className="px-5 py-4">Category</th>
                    <th className="px-5 py-4">Priority</th>
                    <th className="px-5 py-4">Status</th>
                    <th className="px-5 py-4">Created At</th>
                  </tr>
                </thead>

                <tbody className="divide-y divide-gray-200">
                  {tickets.length === 0 ? (
                    <tr>
                      <td
                        colSpan="8"
                        className="px-5 py-10 text-center text-gray-500"
                      >
                        No tickets found
                      </td>
                    </tr>
                  ) : (
                    tickets.map((ticket) => (
                      <tr
                        key={ticket.id}
                        className="transition-colors hover:bg-gray-50"
                      >
                        <td className="whitespace-nowrap px-5 py-4 font-medium text-gray-900">
                          {ticket.id}
                        </td>

                        <td className="whitespace-nowrap px-5 py-4 text-blue-600">
                          {ticket.reportNumber}
                        </td>

                        <td className="px-5 py-4 font-medium text-gray-800">
                          {ticket.title}
                        </td>

                        <td className="max-w-xs px-5 py-4 text-gray-600">
                          {ticket.description}
                        </td>

                        <td className="whitespace-nowrap px-5 py-4 text-gray-600">
                          {ticket.category}
                        </td>

                        <td className="whitespace-nowrap px-5 py-4">
                          <span className="px-3 py-1 text-xs font-semibold text-gray-700">
                            {ticket.priority}
                          </span>
                        </td>

                        <td className="whitespace-nowrap px-5 py-4">
                          <span className=" px-3 py-1 text-xs font-semibold text-blue-700">
                            {ticket.status}
                          </span>
                        </td>

                        <td className="whitespace-nowrap px-5 py-4 text-gray-500">
                          {ticket.createdAt}
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </section>

        <section>
          <div className="mb-6">
            <h1 className="text-2xl font-bold text-gray-900 sm:text-3xl">
              Category
            </h1>
          </div>

          <div className="overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full min-w-[400px] text-left text-sm">
                <thead className="border-b border-gray-200 text-xs uppercase tracking-wider text-gray-600">
                  <tr>
                    <th className="px-5 py-4">ID</th>
                    <th className="px-5 py-4">Category Name</th>
                  </tr>
                </thead>

                <tbody className="divide-y divide-gray-200">
                  {categories.length === 0 ? (
                    <tr>
                      <td colSpan="2" className="px-5 py-10 text-center text-gray-500">
                        No categories found
                      </td>
                    </tr>
                  ) : (
                    categories.map((category) => (
                      <tr
                        key={category.id}
                        className="transition-colors hover:bg-gray-50"
                      >
                        <td className="whitespace-nowrap px-5 py-4 font-medium text-gray-900">
                          {category.id}
                        </td>
                        <td className="px-5 py-4 text-gray-700">
                          {category.categoryName}
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </section>

        
      </div>
    </main>
  );
}

export default App;
