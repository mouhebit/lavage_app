import { TestBed } from '@angular/core/testing';

import { AdminFinanceService } from './admin-finance.service';

describe('AdminFinanceService', () => {
  let service: AdminFinanceService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(AdminFinanceService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
