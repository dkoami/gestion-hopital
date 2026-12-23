import { TestBed } from '@angular/core/testing';

import { Conjoint } from './conjoint';

describe('Conjoint', () => {
  let service: Conjoint;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(Conjoint);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
