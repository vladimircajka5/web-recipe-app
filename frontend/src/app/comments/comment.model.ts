export interface CommentDto {
  id: number;
  authorId: number;
  authorUsername: string;
  text: string;
  createdAt: string;
  parentId: number | null;
}

export interface CreateCommentData {
  text: string;
}

export type CommentSortDirection = 'ASC' | 'DESC';