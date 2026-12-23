import { TestBed } from '@angular/core/testing';

import { Maternite } from './maternite';

describe('Maternite', () => {
  let service: Maternite;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(Maternite);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
