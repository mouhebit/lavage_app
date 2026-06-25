import { TestBed } from '@angular/core/testing';

import { AdminQueueService } from './admin-queue.service';

describe('AdminQueueService', () => {
  let service: AdminQueueService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(AdminQueueService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
