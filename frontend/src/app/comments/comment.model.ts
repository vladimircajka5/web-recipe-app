export interface CommentDto {
  id: number;
  authorId: number;
  authorUsername: string;
  text: string;
  createdAt: string;
}

export interface CreateCommentData {
  text: string;
}

export type CommentSortDirection = 'ASC' | 'DESC';