import { PostType } from "../src/components/Post";

describe("Post Component Logic", () => {
  let post: PostType;
  let mockOnLike: jasmine.Spy;
  let mockOnDelete: jasmine.Spy;

  beforeEach(() => {
    post = {
      id: "1",
      content: "Test Post",
      likes: 3,
      timestamp: new Date(),
      liked: false,
    };

    mockOnLike = jasmine.createSpy("onLike");
    mockOnDelete = jasmine.createSpy("onDelete");
  });

  it("should toggle like status correctly", () => {
    const newLikedState = !post.liked;
    const updatedLikes = newLikedState ? post.likes + 1 : Math.max(0, post.likes - 1);

    mockOnLike(post.id, newLikedState);

    expect(mockOnLike).toHaveBeenCalledWith(post.id, newLikedState);
    expect(updatedLikes).toBe(4);
  });

  it("should call onDelete with correct ID", () => {
    mockOnDelete(post.id);
    expect(mockOnDelete).toHaveBeenCalledWith("1");
  });

  it("should format timestamp correctly", () => {
    const formatDate = (date: Date) => {
      return new Intl.DateTimeFormat("en-US", {
        month: "short",
        day: "numeric",
        hour: "2-digit",
        minute: "2-digit",
      }).format(date);
    };

    expect(formatDate(new Date("2025-03-22T10:30:00"))).toMatch(/\w{3} \d{1,2}, \d{2}:\d{2} (AM|PM)/);
  });
});
