export interface CommentDto {
  id: number;
  authorId: number;
  authorUsername: string;
  text: string;
  createdAt: string;
  parentId: number | null;
  photoIds: string[];
}

export interface CreateCommentData {
  text: string;
}

export interface UpdateCommentData {
  text: string;
  removedPhotoIds: string[];
}

export type CommentSortDirection = 'ASC' | 'DESC';