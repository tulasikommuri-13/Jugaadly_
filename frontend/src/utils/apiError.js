
export function getApiError(error) {
  if (!error.response) {
    if (error.code === "ECONNABORTED") {
      return "Request timed out. Please try again.";
    }

    return "Unable to connect to the server.";
  }

  const { status, data } = error.response;

  if (typeof data?.message === "string" && data.message) {
    return data.message;
  }

  if (typeof data?.error === "string" && data.error) {
    if (data.fields && typeof data.fields === "object") {
      return Object.entries(data.fields)
        .map(([field, message]) => `${field}: ${message}`)
        .join(" · ");
    }
    return data.error;
  }

  switch (status) {
    case 400:
      return "Please enter valid information.";

    case 401:
      return "Authentication failed or session expired.";

    case 403:
      return "You do not have permission for this action.";

    case 404:
      return "The requested resource was not found.";

    case 409:
      return "A conflict occurred. Please refresh and try again.";

    case 422:
      return "This operation is not permitted.";

    case 429:
      return "Too many requests. Please try again later.";

    case 500:
      return "Server error. Please try again later.";

    default:
      return "Something went wrong.";
  }
}
